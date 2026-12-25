package com.hippo.ehviewer.ui.abyss;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;

import androidx.preference.PreferenceManager;

import com.hippo.ehviewer.EhApplication;
import com.hippo.ehviewer.EhDB;
import com.hippo.ehviewer.Settings;
import com.hippo.ehviewer.client.EhCookieStore;
import com.hippo.ehviewer.client.EhEngine;
import com.hippo.ehviewer.client.EhUrl;
import com.hippo.ehviewer.client.EhUtils;
import com.hippo.ehviewer.client.data.ArchiverData;
import com.hippo.ehviewer.client.data.EhTopListDetail;
import com.hippo.ehviewer.client.data.FavListUrlBuilder;
import com.hippo.ehviewer.client.data.GalleryComment;
import com.hippo.ehviewer.client.data.GalleryDetail;
import com.hippo.ehviewer.client.data.GalleryInfo;
import com.hippo.ehviewer.client.data.GalleryTagGroup;
import com.hippo.ehviewer.client.data.HomeDetail;
import com.hippo.ehviewer.client.data.ListUrlBuilder;
import com.hippo.ehviewer.client.data.PreviewSet;
import com.hippo.ehviewer.client.data.TorrentInfo;
import com.hippo.ehviewer.client.data.topList.TopListInfo;
import com.hippo.ehviewer.client.data.userTag.TagPushParam;
import com.hippo.ehviewer.client.data.userTag.UserTag;
import com.hippo.ehviewer.client.data.userTag.UserTagList;
import com.hippo.ehviewer.client.parser.FavoritesParser;
import com.hippo.ehviewer.client.parser.GalleryListParser;
import com.hippo.ehviewer.client.parser.GalleryPageParser;
import com.hippo.ehviewer.dao.DownloadInfo;
import com.hippo.ehviewer.dao.DownloadLabel;
import com.hippo.ehviewer.dao.HistoryInfo;
import com.hippo.ehviewer.dao.QuickSearch;
import com.hippo.ehviewer.download.DownloadManager;
import com.hippo.ehviewer.download.DownloadService;
import com.hippo.ehviewer.ui.GalleryActivity;
import com.hippo.ehviewer.ui.MainActivity;
import com.hippo.ehviewer.ui.SettingsActivity;
import com.hippo.lib.yorozuya.collect.LongList;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import okhttp3.Cookie;
import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

/**
 * JS bridge for the abyss WebView UI. JS calls Abyss.call(method, paramsJson, cbId);
 * work runs on a background pool and results return via window.__cb(cbId, json).
 * All data comes from the SXJ engine / EhDB / DownloadManager — no mock data.
 */
public class AbyssBridge {

    private final AbyssActivity activity;
    private final WebView webView;
    private final ExecutorService pool = Executors.newFixedThreadPool(4);
    // Last opened detail, for rating/comment/tag calls that need apiUid/apiKey.
    private volatile GalleryDetail lastDetail;
    // Reader page-url cache built from preview sets (index -> /s/ page url).
    private final java.util.Map<Integer, String> pageUrlCache =
            new java.util.concurrent.ConcurrentHashMap<>();
    private volatile int previewPerPage;
    private volatile int previewPagesTotal;

    AbyssBridge(AbyssActivity activity, WebView webView) {
        this.activity = activity;
        this.webView = webView;
    }

    void shutdown() {
        pool.shutdownNow();
    }

    private OkHttpClient client() {
        return EhApplication.getOkHttpClient(activity);
    }

    @JavascriptInterface
    public void call(String method, String paramsJson, String cbId) {
        pool.execute(() -> {
            JSONObject out = new JSONObject();
            try {
                JSONObject p = paramsJson == null || paramsJson.isEmpty()
                        ? new JSONObject() : new JSONObject(paramsJson);
                JSONObject data = dispatch(method, p);
                out.put("ok", true);
                out.put("data", data == null ? new JSONObject() : data);
            } catch (Throwable e) {
                try {
                    out.put("ok", false);
                    out.put("error", friendlyError(e));
                } catch (Exception ignored) {
                }
            }
            String js = "window.__cb && __cb(" + JSONObject.quote(cbId) + ","
                    + JSONObject.quote(out.toString()) + ")";
            activity.eval(js);
        });
    }

    /** Real cause, in words the user can act on. Never swallow it. */
    private static String friendlyError(Throwable e) {
        String msg = e.getMessage();
        String detail = msg == null ? e.getClass().getSimpleName() : msg;
        if (e instanceof java.net.UnknownHostException) {
            return "域名解析失败，网络可能被墙或 DNS 不通（" + detail + "）";
        }
        if (e instanceof java.net.SocketTimeoutException
                || e instanceof java.net.ConnectException) {
            return "连接超时/被拒绝，网络可能被墙或站点不可达（" + detail + "）";
        }
        if (e instanceof javax.net.ssl.SSLException) {
            return "TLS 握手失败，连接可能被干扰（" + detail + "）";
        }
        return detail;
    }

    /** Fire-and-forget UI state from JS (theme flip, gesture exclusion). */
    @JavascriptInterface
    public void ui(String what, String value) {
        activity.runOnUiThread(() -> {
            if ("lightFace".equals(what)) {
                activity.setLightBars("1".equals(value));
            } else if ("edgeExclusion".equals(what)) {
                activity.setLeftEdgeExclusion("1".equals(value));
            }
        });
    }

    private JSONObject dispatch(String method, JSONObject p) throws Throwable {
        switch (method) {
            case "state": return state();
            case "list": return list(p);
            case "favorites": return favorites(p);
            case "history": return history(p);
            case "historyClear": EhDB.clearHistoryInfo(); return ok();
            case "historyDelete": return historyDelete(p);
            case "downloads": return downloads(p);
            case "downloadAction": return downloadAction(p);
            case "downloadLabels": return downloadLabels();
            case "labelAction": return labelAction(p);
            case "detail": return detail(p);
            case "previews": return previews(p);
            case "rate": return rate(p);
            case "fav": return fav(p);
            case "localFav": return localFav(p);
            case "comment": return comment(p);
            case "commentVote": return commentVote(p);
            case "commentEditGet": return commentEditGet(p);
            case "torrent": return torrent(p);
            case "archive": return archive(p);
            case "archiveDownload": return archiveDownload(p);
            case "quota": return quota(false);
            case "quotaReset": return quota(true);
            case "topList": return topList(p);
            case "quickSearch": return quickSearch(p);
            case "quickSearchAdd": return quickSearchAdd(p);
            case "quickSearchDelete": return quickSearchDelete(p);
            case "subscriptions": return subscriptions();
            case "subscriptionAction": return subscriptionAction(p);
            case "firstRun": return firstRun(p);
            case "guest": return guest();
            case "exitApp":
                activity.runOnUiThread(() -> activity.finishAffinity());
                return ok();
            case "lockGate": return lockGate();
            case "webLogin": return webLogin(p);
            case "signIn": return signIn(p);
            case "cookieSignIn": return cookieSignIn(p);
            case "signOut": return signOut();
            case "site": return site(p);
            case "prefs": return prefs(p);
            case "prefSet": return prefSet(p);
            case "pageImage": return pageImage(p);
            case "savePage": return savePage(p, false);
            case "sharePage": return savePage(p, true);
            case "openNative": return openNative(p);
            case "openReader": return openReader(p);
            case "share": return share(p);
            case "browser": return browser(p);
            case "copy": return copy(p);
            case "pickFile": pickFile(p.optString("kind")); return ok();
            default: throw new IllegalArgumentException("unknown method " + method);
        }
    }

    private JSONObject ok() throws Exception {
        return new JSONObject().put("done", true);
    }

    // ---------- state / account / site ----------

    private JSONObject state() throws Exception {
        EhCookieStore store = EhApplication.getEhCookieStore(activity);
        boolean signedIn = store.hasSignedIn();
        // Web login harvests cookies but no display name; fill it once.
        if (signedIn && (Settings.getDisplayName() == null
                || Settings.getDisplayName().isEmpty())) {
            try {
                com.hippo.ehviewer.client.parser.ProfileParser.Result r =
                        EhEngine.getProfile(null, client());
                if (r != null) {
                    if (r.displayName != null) Settings.putDisplayName(r.displayName);
                    if (r.avatar != null) Settings.putAvatar(r.avatar);
                }
            } catch (Throwable ignored) {
            }
        }
        JSONObject o = new JSONObject();
        o.put("signedIn", signedIn);
        // Single truth source: guest = not signed in, but sign-in gate
        // already passed (guest choice or first-run completed).
        o.put("guest", !signedIn && !EhUtils.needSignedIn(activity));
        o.put("displayName", Settings.getDisplayName());
        o.put("avatar", Settings.getAvatar());
        o.put("site", Settings.getGallerySite());
        o.put("showLimits", Settings.getShowEhLimits());
        // First-run gates, rendered by the abyss HTML (never native).
        o.put("showWarning", Settings.getShowWarning());
        o.put("askAnalytics", Settings.getAskAnalytics());
        o.put("selectSite", Settings.getSelectSite());
        o.put("needSignIn", EhUtils.needSignedIn(activity));
        o.put("versionName", versionName());
        o.put("versionCode", versionCode());
        return o;
    }

    private String versionName() {
        try {
            return activity.getPackageManager()
                    .getPackageInfo(activity.getPackageName(), 0).versionName;
        } catch (Exception e) {
            return "";
        }
    }

    private int versionCode() {
        try {
            return activity.getPackageManager()
                    .getPackageInfo(activity.getPackageName(), 0).versionCode;
        } catch (Exception e) {
            return 0;
        }
    }

    /** First-run steps from the abyss HTML: warning / analytics / site. */
    private JSONObject firstRun(JSONObject p) throws Exception {
        String step = p.optString("step");
        switch (step) {
            case "warning":
                Settings.putShowWarning(false);
                break;
            case "analytics":
                boolean agree = p.optBoolean("agree", false);
                Settings.putEnableAnalytics(agree);
                if (agree) {
                    com.hippo.ehviewer.Analytics.start(activity);
                }
                Settings.putAskAnalytics(false);
                break;
            case "site":
                Settings.putGallerySite(p.optInt("site", EhUrl.SITE_E));
                Settings.putSelectSite(false);
                break;
            default:
                throw new IllegalArgumentException("unknown first-run step " + step);
        }
        return state();
    }

    private JSONObject guest() throws Exception {
        Settings.putGallerySite(EhUrl.SITE_E);
        Settings.putNeedSignIn(false);
        return state();
    }

    /** After first-run completes in HTML, hand over to pattern lock if set. */
    private JSONObject lockGate() throws Exception {
        boolean locked = activity.lockGatePending();
        if (locked) {
            activity.runOnUiThread(() -> {
                activity.startLockGate();
                activity.finish();
            });
        }
        return new JSONObject().put("locked", locked);
    }

    private JSONObject webLogin(JSONObject p) throws Exception {
        boolean holy = p.optBoolean("holy", false);
        activity.runOnUiThread(() -> {
            Intent intent = new Intent(activity, AbyssWebLoginActivity.class);
            intent.putExtra(AbyssWebLoginActivity.EXTRA_HOLY, holy);
            activity.startActivity(intent);
        });
        return ok();
    }

    private JSONObject signIn(JSONObject p) throws Throwable {
        String username = p.optString("username").trim();
        String password = p.optString("password");
        if (username.isEmpty() || password.isEmpty()) {
            throw new IllegalArgumentException("用户名和密码都要填");
        }
        String name = EhEngine.signIn(null, client(), username, password);
        // Forums response cookies may be host-scoped; copy the login
        // cookies to E / Ex / forums so every domain sees the session.
        EhCookieStore store = EhApplication.getEhCookieStore(activity);
        syncLoginCookies(store);
        if (!store.hasSignedIn()) {
            throw new IllegalStateException(
                    "登录响应未返回 ipb_member_id/ipb_pass_hash，Cookie 未落盘");
        }
        if (name != null) Settings.putDisplayName(name);
        Settings.putNeedSignIn(false);
        // Refresh avatar/display name like the native flow does.
        try {
            com.hippo.ehviewer.client.parser.ProfileParser.Result r =
                    EhEngine.getProfile(null, client());
            if (r != null) {
                if (r.displayName != null) Settings.putDisplayName(r.displayName);
                if (r.avatar != null) Settings.putAvatar(r.avatar);
            }
        } catch (Throwable ignored) {
        }
        return state();
    }

    private JSONObject cookieSignIn(JSONObject p) throws Throwable {
        String memberId = p.optString("memberId").trim();
        String passHash = p.optString("passHash").trim();
        if (memberId.isEmpty() || passHash.isEmpty()) {
            throw new IllegalArgumentException(
                    "ipb_member_id 和 ipb_pass_hash 都要填");
        }
        EhCookieStore store = EhApplication.getEhCookieStore(activity);
        addCookie(store, EhCookieStore.KEY_IPD_MEMBER_ID, memberId);
        addCookie(store, EhCookieStore.KEY_IPD_PASS_HASH, passHash);
        String igneous = p.optString("igneous").trim();
        if (!igneous.isEmpty()) addCookie(store, EhCookieStore.KEY_IGNEOUS, igneous);
        // Presence of cookies is not login. Verify against forums profile;
        // on failure roll back so state() never claims a fake session.
        try {
            com.hippo.ehviewer.client.parser.ProfileParser.Result r =
                    EhEngine.getProfile(null, client());
            if (r == null || r.displayName == null) {
                throw new IllegalStateException("forums 未识别这组 Cookie");
            }
            Settings.putDisplayName(r.displayName);
            if (r.avatar != null) Settings.putAvatar(r.avatar);
        } catch (Throwable e) {
            store.signOut();
            throw new IllegalStateException(
                    "Cookie 未通过验证：" + friendlyError(e));
        }
        Settings.putNeedSignIn(false);
        return state();
    }

    /** Copy ipb/igneous cookies found on any domain to E, Ex and forums. */
    private void syncLoginCookies(EhCookieStore store) {
        java.util.Map<String, String> found = new java.util.HashMap<>();
        for (String domain : new String[]{EhUrl.DOMAIN_E, EhUrl.DOMAIN_EX,
                EhUrl.DOMAIN_FORUMS}) {
            HttpUrl url = HttpUrl.parse("https://" + domain + "/");
            if (url == null) continue;
            for (Cookie cookie : store.getCookies(url)) {
                if (EhCookieStore.KEY_IPD_MEMBER_ID.equals(cookie.name())
                        || EhCookieStore.KEY_IPD_PASS_HASH.equals(cookie.name())
                        || EhCookieStore.KEY_IGNEOUS.equals(cookie.name())) {
                    found.put(cookie.name(), cookie.value());
                }
            }
        }
        for (java.util.Map.Entry<String, String> e : found.entrySet()) {
            addCookie(store, e.getKey(), e.getValue());
        }
    }

    private void addCookie(EhCookieStore store, String name, String value) {
        if (value == null || value.isEmpty()) return;
        for (String domain : new String[]{EhUrl.DOMAIN_E, EhUrl.DOMAIN_EX,
                EhUrl.DOMAIN_FORUMS}) {
            Cookie cookie = new Cookie.Builder()
                    .name(name).value(value).domain(domain).path("/")
                    .expiresAt(Long.MAX_VALUE).build();
            HttpUrl url = HttpUrl.parse("https://" + domain + "/");
            if (url != null) store.saveFromResponse(url, java.util.Collections.singletonList(cookie));
        }
    }

    private JSONObject signOut() throws Exception {
        // Full native sign-out flow: clears cookies/avatar/name and sets
        // needSignIn, so the abyss HTML login page gates the next entry.
        EhUtils.signOut(activity);
        return state();
    }

    private JSONObject site(JSONObject p) throws Exception {
        if (p.has("site")) Settings.putGallerySite(p.optInt("site"));
        return state();
    }

    // ---------- lists ----------

    private JSONObject list(JSONObject p) throws Throwable {
        String href = p.optString("href");
        String url;
        int mode = p.optInt("mode", ListUrlBuilder.MODE_NORMAL);
        if (!href.isEmpty()) {
            url = href;
        } else {
            ListUrlBuilder b = new ListUrlBuilder();
            b.setMode(mode);
            b.setKeyword(emptyToNull(p.optString("keyword")));
            if (p.has("category")) b.setCategory(p.optInt("category"));
            if (p.has("advance")) b.setAdvanceSearch(p.optInt("advance"));
            if (p.has("minRating")) b.setMinRating(p.optInt("minRating"));
            if (p.has("pageFrom")) b.setPageFrom(p.optInt("pageFrom"));
            if (p.has("pageTo")) b.setPageTo(p.optInt("pageTo"));
            url = b.build();
        }
        GalleryListParser.Result r = EhEngine.getGalleryList(null, client(), url, mode);
        JSONObject o = new JSONObject();
        o.put("items", itemsJson(r.galleryInfoList));
        o.put("nextHref", r.nextHref);
        o.put("prevHref", r.prevHref);
        o.put("pages", r.pages);
        o.put("resultCount", r.resultCount);
        o.put("noWatchedTags", r.noWatchedTags);
        if (r.customErrorString != null) o.put("customError", r.customErrorString);
        return o;
    }

    private JSONObject favorites(JSONObject p) throws Throwable {
        int cat = p.optInt("cat", FavListUrlBuilder.FAV_CAT_ALL);
        String keyword = p.optString("keyword");
        if (cat == FavListUrlBuilder.FAV_CAT_LOCAL) {
            List<GalleryInfo> list = keyword.isEmpty()
                    ? EhDB.getAllLocalFavorites()
                    : EhDB.searchLocalFavorites("%" + keyword + "%");
            JSONObject o = new JSONObject();
            o.put("items", itemsJson(list));
            o.put("local", true);
            return o;
        }
        String href = p.optString("href");
        String url;
        if (!href.isEmpty()) {
            url = href;
        } else {
            FavListUrlBuilder b = new FavListUrlBuilder();
            b.setFavCat(cat);
            b.setKeyword(emptyToNull(keyword));
            url = b.build();
        }
        FavoritesParser.Result r = EhEngine.getFavorites(null, client(), url, true);
        JSONObject o = new JSONObject();
        o.put("items", itemsJson(r.galleryInfoList));
        o.put("nextHref", r.nextHref);
        o.put("pages", r.pages);
        o.put("resultCount", r.resultCount);
        if (r.catArray != null) {
            JSONArray cats = new JSONArray();
            for (int i = 0; i < r.catArray.length; i++) {
                JSONObject c = new JSONObject();
                c.put("name", r.catArray[i]);
                c.put("count", r.countArray != null && i < r.countArray.length ? r.countArray[i] : 0);
                cats.put(c);
            }
            o.put("cats", cats);
        }
        return o;
    }

    private JSONObject history(JSONObject p) throws Exception {
        String keyword = p.optString("keyword").toLowerCase();
        JSONArray arr = new JSONArray();
        org.greenrobot.greendao.query.LazyList<HistoryInfo> lazy = EhDB.getHistoryLazyList();
        try {
            for (HistoryInfo info : lazy) {
                if (!keyword.isEmpty() && (info.title == null
                        || !info.title.toLowerCase().contains(keyword))) continue;
                arr.put(itemJson(info));
                if (arr.length() >= 500) break;
            }
        } finally {
            lazy.close();
        }
        return new JSONObject().put("items", arr);
    }

    private JSONObject historyDelete(JSONObject p) throws Exception {
        long gid = p.optLong("gid");
        org.greenrobot.greendao.query.LazyList<HistoryInfo> lazy = EhDB.getHistoryLazyList();
        try {
            for (HistoryInfo info : lazy) {
                if (info.gid == gid) {
                    EhDB.deleteHistoryInfo(info);
                    break;
                }
            }
        } finally {
            lazy.close();
        }
        return ok();
    }

    // ---------- downloads ----------

    private JSONObject downloads(JSONObject p) throws Exception {
        DownloadManager dm = EhApplication.getDownloadManager(activity);
        String label = p.optString("label");
        String keyword = p.optString("keyword").toLowerCase();
        List<DownloadInfo> list = label.isEmpty()
                ? dm.getAllDownloadInfoList() : dm.getLabelDownloadInfoList(label);
        JSONArray arr = new JSONArray();
        if (list != null) {
            for (DownloadInfo info : list) {
                if (!keyword.isEmpty() && (info.title == null
                        || !info.title.toLowerCase().contains(keyword))) continue;
                JSONObject o = itemJson(info);
                o.put("state", info.state);
                o.put("label", info.label);
                o.put("finished", info.finished);
                o.put("downloaded", info.downloaded);
                o.put("total", info.total);
                o.put("speed", info.speed);
                o.put("legacy", info.legacy);
                arr.put(o);
            }
        }
        JSONObject o = new JSONObject();
        o.put("items", arr);
        o.put("labels", labelsJson(dm));
        return o;
    }

    private JSONArray labelsJson(DownloadManager dm) throws Exception {
        JSONArray arr = new JSONArray();
        List<DownloadLabel> labels = dm.getLabelList();
        if (labels != null) {
            for (DownloadLabel l : labels) {
                JSONObject o = new JSONObject();
                o.put("label", l.getLabel());
                o.put("count", dm.getLabelCount(l.getLabel()));
                arr.put(o);
            }
        }
        return arr;
    }

    private JSONObject downloadLabels() throws Exception {
        DownloadManager dm = EhApplication.getDownloadManager(activity);
        return new JSONObject().put("labels", labelsJson(dm));
    }

    private JSONObject downloadAction(JSONObject p) throws Exception {
        DownloadManager dm = EhApplication.getDownloadManager(activity);
        String action = p.optString("action");
        long gid = p.optLong("gid");
        switch (action) {
            case "add": {
                // Starting downloads goes through DownloadService (foreground
                // service); DownloadManager.addDownload alone does not start.
                GalleryInfo info = infoFrom(p);
                String label = p.optString("label");
                activity.runOnUiThread(() -> {
                    Intent intent = new Intent(activity, DownloadService.class);
                    intent.setAction(DownloadService.ACTION_START);
                    intent.putExtra(DownloadService.KEY_LABEL,
                            label.isEmpty() ? null : label);
                    intent.putExtra(DownloadService.KEY_GALLERY_INFO, info);
                    activity.startService(intent);
                });
                break;
            }
            case "start": {
                activity.runOnUiThread(() -> {
                    LongList list = new LongList();
                    list.add(gid);
                    Intent intent = new Intent(activity, DownloadService.class);
                    intent.setAction(DownloadService.ACTION_START_RANGE);
                    intent.putExtra(DownloadService.KEY_GID_LIST, list);
                    activity.startService(intent);
                });
                break;
            }
            case "stop": dm.stopDownload(gid); break;
            case "delete": dm.deleteDownload(gid); break;
            case "startAll": {
                activity.runOnUiThread(() -> {
                    Intent intent = new Intent(activity, DownloadService.class);
                    intent.setAction(DownloadService.ACTION_START_ALL);
                    activity.startService(intent);
                });
                break;
            }
            case "stopAll": dm.stopAllDownload(); break;
            case "changeLabel": {
                DownloadInfo info = dm.getDownloadInfo(gid);
                if (info != null) {
                    dm.changeLabel(java.util.Collections.singletonList(info),
                            p.optString("label"));
                }
                break;
            }
            case "resetProgress": dm.resetAllReadingProgress(); break;
            default: throw new IllegalArgumentException("download action " + action);
        }
        return downloads(new JSONObject());
    }

    private JSONObject labelAction(JSONObject p) throws Exception {
        DownloadManager dm = EhApplication.getDownloadManager(activity);
        String action = p.optString("action");
        switch (action) {
            case "add": dm.addLabel(p.optString("label")); break;
            case "rename": dm.renameLabel(p.optString("from"), p.optString("to")); break;
            case "delete": dm.deleteLabel(p.optString("label")); break;
            default: throw new IllegalArgumentException("label action " + action);
        }
        return downloadLabels();
    }

    // ---------- detail ----------

    private JSONObject detail(JSONObject p) throws Throwable {
        long gid = p.optLong("gid");
        String token = p.optString("token");
        String url = p.optString("url");
        if (url.isEmpty()) url = EhUrl.getGalleryDetailUrl(gid, token);
        GalleryDetail d = EhEngine.getGalleryDetail(null, client(), url);
        lastDetail = d;
        pageUrlCache.clear();
        previewPagesTotal = d.previewPages;
        if (d.previewSet != null) {
            previewPerPage = d.previewSet.size();
            for (int i = 0; i < d.previewSet.size(); i++) {
                String pu = d.previewSet.getPageUrlAt(i);
                if (pu != null) pageUrlCache.put(d.previewSet.getPosition(i), pu);
            }
        }
        EhDB.putHistoryInfo(d);
        JSONObject o = itemJson(d);
        o.put("apiUid", d.apiUid);
        o.put("torrentCount", d.torrentCount);
        o.put("favoriteCount", d.favoriteCount);
        o.put("isFavorited", d.isFavorited);
        o.put("ratingCount", d.ratingCount);
        o.put("language", d.language);
        o.put("size", d.size);
        o.put("parent", d.parent);
        o.put("visible", d.visible);
        o.put("previewPages", d.previewPages);
        o.put("localFav", EhDB.containLocalFavorites(d.gid));
        o.put("downloadState", EhApplication.getDownloadManager(activity).getDownloadState(d.gid));
        JSONArray tags = new JSONArray();
        if (d.tags != null) {
            for (GalleryTagGroup g : d.tags) {
                JSONObject go = new JSONObject();
                go.put("group", g.groupName);
                JSONArray ta = new JSONArray();
                for (int i = 0; i < g.size(); i++) ta.put(g.getTagAt(i));
                go.put("tags", ta);
                tags.put(go);
            }
        }
        o.put("tagGroups", tags);
        o.put("comments", commentsJson(d));
        o.put("previews", previewsJson(d.previewSet, d.gid));
        if (d.newVersions != null && d.newVersions.length > 0) {
            JSONArray nv = new JSONArray();
            for (com.hippo.ehviewer.client.data.NewVersion v : d.newVersions) {
                JSONObject vo = new JSONObject();
                vo.put("versionUrl", v.versionUrl);
                vo.put("versionName", v.versionName);
                nv.put(vo);
            }
            o.put("newVersions", nv);
        }
        return o;
    }

    private JSONArray commentsJson(GalleryDetail d) throws Exception {
        JSONArray arr = new JSONArray();
        if (d.comments != null && d.comments.comments != null) {
            for (GalleryComment c : d.comments.comments) {
                JSONObject o = new JSONObject();
                o.put("id", c.id);
                o.put("user", c.user);
                o.put("score", c.score);
                o.put("time", c.time);
                o.put("comment", c.comment);
                o.put("editable", c.editable);
                o.put("voteUpAble", c.voteUpAble);
                o.put("voteUpEd", c.voteUpEd);
                o.put("voteDownAble", c.voteDownAble);
                o.put("voteDownEd", c.voteDownEd);
                o.put("voteState", c.voteState);
                arr.put(o);
            }
        }
        return arr;
    }

    private JSONArray previewsJson(PreviewSet set, long gid) throws Exception {
        JSONArray arr = new JSONArray();
        if (set == null) return arr;
        for (int i = 0; i < set.size(); i++) {
            JSONObject o = new JSONObject();
            o.put("index", set.getPosition(i));
            o.put("pageUrl", set.getPageUrlAt(i));
            com.hippo.ehviewer.client.data.GalleryPreview gp = set.getGalleryPreview(gid, i);
            if (gp != null) {
                // GalleryPreview fields are package-private; read reflectively.
                o.put("imageUrl", field(gp, "imageUrl"));
                o.put("offsetX", field(gp, "offsetX"));
                o.put("offsetY", field(gp, "offsetY"));
                o.put("clipWidth", field(gp, "clipWidth"));
                o.put("clipHeight", field(gp, "clipHeight"));
            }
            arr.put(o);
        }
        return arr;
    }

    private JSONObject previews(JSONObject p) throws Throwable {
        long gid = p.optLong("gid");
        String token = p.optString("token");
        int page = p.optInt("page", 0);
        String url = EhUrl.getGalleryDetailUrl(gid, token, page, false);
        android.util.Pair<PreviewSet, Integer> r =
                EhEngine.getPreviewSet(null, client(), url);
        if (r.first != null) {
            if (previewPerPage == 0) previewPerPage = r.first.size();
            for (int i = 0; i < r.first.size(); i++) {
                String pu = r.first.getPageUrlAt(i);
                if (pu != null) pageUrlCache.put(r.first.getPosition(i), pu);
            }
        }
        JSONObject o = new JSONObject();
        o.put("previews", previewsJson(r.first, gid));
        o.put("previewPages", r.second);
        return o;
    }

    private GalleryDetail requireDetail(JSONObject p) {
        GalleryDetail d = lastDetail;
        if (d == null || d.gid != p.optLong("gid", d == null ? -1 : d.gid)) {
            throw new IllegalStateException("detail not loaded");
        }
        return d;
    }

    private JSONObject rate(JSONObject p) throws Throwable {
        GalleryDetail d = requireDetail(p);
        com.hippo.ehviewer.client.parser.RateGalleryParser.Result r = EhEngine.rateGallery(
                null, client(), d.apiUid, d.apiKey, d.gid, d.token,
                (float) p.optDouble("rating"));
        JSONObject o = new JSONObject();
        o.put("rating", r.rating);
        o.put("ratingCount", r.ratingCount);
        return o;
    }

    private JSONObject fav(JSONObject p) throws Throwable {
        long gid = p.optLong("gid");
        String token = p.optString("token");
        if (p.optBoolean("remove")) {
            // modifyFavorites with dstCat -1 removes from favorites.
            String url = EhUrl.getFavoritesUrl();
            EhEngine.modifyFavorites(null, client(), url, new long[]{gid}, -1, false);
        } else {
            EhEngine.addFavorites(null, client(), gid, token,
                    p.optInt("cat", 0), p.optString("note"));
        }
        return ok();
    }

    private JSONObject localFav(JSONObject p) throws Exception {
        long gid = p.optLong("gid");
        if (p.optBoolean("remove")) {
            EhDB.removeLocalFavorites(gid);
        } else {
            EhDB.putLocalFavorite(infoFrom(p));
        }
        return new JSONObject().put("localFav", EhDB.containLocalFavorites(gid));
    }

    private JSONObject comment(JSONObject p) throws Throwable {
        GalleryDetail d = requireDetail(p);
        String url = EhUrl.getGalleryDetailUrl(d.gid, d.token);
        String id = p.optString("id");
        com.hippo.ehviewer.client.data.GalleryCommentList list =
                EhEngine.commentGallery(null, client(), url,
                        p.optString("comment"), id.isEmpty() ? null : id);
        d.comments = list;
        return new JSONObject().put("comments", commentsJson(d));
    }

    private JSONObject commentVote(JSONObject p) throws Throwable {
        GalleryDetail d = requireDetail(p);
        com.hippo.ehviewer.client.parser.VoteCommentParser.Result r = EhEngine.voteComment(
                null, client(), d.apiUid, d.apiKey, d.gid, d.token,
                p.optLong("commentId"), p.optInt("vote"));
        JSONObject o = new JSONObject();
        o.put("id", r.id);
        o.put("score", r.score);
        o.put("vote", r.vote);
        return o;
    }

    private JSONObject commentEditGet(JSONObject p) throws Throwable {
        GalleryDetail d = requireDetail(p);
        com.hippo.ehviewer.client.parser.GetEditCommentParser.Result r =
                EhEngine.getEditComment(null, client(), d.apiUid, d.apiKey,
                        d.gid, d.token, p.optLong("commentId"));
        JSONObject o = new JSONObject();
        o.put("id", r.id);
        o.put("comment", r.comment);
        return o;
    }

    private JSONObject torrent(JSONObject p) throws Throwable {
        GalleryDetail d = requireDetail(p);
        TorrentInfo[] list = EhEngine.getTorrentList(null, client(),
                d.torrentUrl, d.gid, d.token);
        JSONArray arr = new JSONArray();
        if (list != null) {
            for (TorrentInfo t : list) {
                JSONObject o = new JSONObject();
                o.put("url", t.url);
                o.put("name", t.name);
                o.put("posted", t.posted);
                arr.put(o);
            }
        }
        return new JSONObject().put("torrents", arr);
    }

    private JSONObject archive(JSONObject p) throws Throwable {
        GalleryDetail d = requireDetail(p);
        ArchiverData a = EhEngine.getArchiver(null, client(), d.archiveUrl, d.gid, d.token);
        JSONObject o = new JSONObject();
        if (a != null) {
            o.put("galleryName", a.galleryName);
            o.put("funds", a.funds);
            o.put("originalCost", a.originalCost);
            o.put("originalSize", a.originalSize);
            o.put("originalUrl", a.originalUrl);
            o.put("resampleCost", a.resampleCost);
            o.put("resampleSize", a.resampleSize);
            o.put("resampleUrl", a.resampleUrl);
        }
        // H@H archive list
        try {
            android.util.Pair<String, android.util.Pair<String, String>[]> r =
                    EhEngine.getArchiveList(null, client(), d.archiveUrl, d.gid, d.token);
            JSONArray arr = new JSONArray();
            if (r != null && r.second != null) {
                for (android.util.Pair<String, String> pair : r.second) {
                    JSONObject po = new JSONObject();
                    po.put("name", pair.first);
                    po.put("value", pair.second);
                    arr.put(po);
                }
            }
            o.put("hath", arr);
            if (r != null) o.put("hathFunds", r.first);
        } catch (Throwable ignored) {
        }
        return o;
    }

    private JSONObject archiveDownload(JSONObject p) throws Throwable {
        GalleryDetail d = requireDetail(p);
        String kind = p.optString("kind"); // original | resample | hath value
        if ("original".equals(kind) || "resample".equals(kind)) {
            ArchiverData a = EhEngine.getArchiver(null, client(), d.archiveUrl, d.gid, d.token);
            String url = "original".equals(kind) ? a.originalUrl : a.resampleUrl;
            String referer = EhUrl.getGalleryDetailUrl(d.gid, d.token);
            String result = EhEngine.downloadArchiver(null, client(), url, referer,
                    "original".equals(kind) ? "org" : "res", null);
            return new JSONObject().put("result", result);
        }
        EhEngine.downloadArchive(null, client(), d.gid, d.token,
                p.optString("or"), p.optString("res"));
        return ok();
    }

    // ---------- quota (real SXJ implementation) ----------

    private JSONObject quota(boolean reset) throws Throwable {
        EhCookieStore store = EhApplication.getEhCookieStore(activity);
        JSONObject o = new JSONObject();
        o.put("signedIn", store.hasSignedIn());
        o.put("showLimits", Settings.getShowEhLimits());
        if (!store.hasSignedIn()) return o;
        HomeDetail h = reset
                ? EhEngine.resetLimit(null, client())
                : EhEngine.getHomeDetail(null, client());
        o.put("used", h.used);
        o.put("total", h.total);
        // total == 0 means IP-based account: the site no longer exposes
        // concrete numbers. Report that state; never invent a percentage.
        o.put("ipBased", h.total == 0);
        o.put("limitsText", h.getImageLimits(activity));
        o.put("resetCost", h.getResetCost());
        o.put("resetCostValue", h.resetCost());
        o.put("gpTotal", h.getCountGP(activity));
        o.put("gpGalleryVisits", h.getFromGalleryVisits());
        o.put("gpTorrent", h.getFromTorrentCompletions());
        o.put("gpArchive", h.getFromArchiveDownloads());
        o.put("gpHath", h.getFromHentaiAtHome());
        o.put("moderationPower", h.getCurrentModerationPower());
        return o;
    }

    // ---------- toplist / quick search / subscriptions ----------

    private JSONObject topList(JSONObject p) throws Throwable {
        String url = p.optString("url");
        if (url.isEmpty()) url = EhUrl.getTopListUrl();
        EhTopListDetail d = EhEngine.getTopList(null, client(), url);
        JSONObject o = new JSONObject();
        o.put("title", d.title);
        o.put("gallery", topListJson(d.galleryTopListInfo));
        o.put("uploader", topListJson(d.uploaderTopListInfo));
        o.put("tagging", topListJson(d.taggingTopListInfo));
        o.put("hath", topListJson(d.hentaiHomeTopListInfo));
        o.put("tracker", topListJson(d.ehTrackerTopListInfo));
        o.put("cleanup", topListJson(d.cleanUpTopListInfo));
        o.put("rating", topListJson(d.ratingAndReviewingTopListInfo));
        return o;
    }

    private JSONObject topListJson(TopListInfo info) throws Exception {
        JSONObject o = new JSONObject();
        if (info == null) return o;
        o.put("title", info.title);
        o.put("allTime", topItemsJson(info.allTimeTopList));
        o.put("pastYear", topItemsJson(info.pastYearTopList));
        o.put("pastMonth", topItemsJson(info.pastMonthTopList));
        o.put("yesterday", topItemsJson(info.yesterdayTopList));
        return o;
    }

    private JSONArray topItemsJson(
            com.hippo.ehviewer.client.data.topList.TopListItemArray array) throws Exception {
        JSONArray arr = new JSONArray();
        if (array == null || array.itemArray == null) return arr;
        for (com.hippo.ehviewer.client.data.topList.TopListItem item : array.itemArray) {
            JSONObject o = new JSONObject();
            o.put("href", item.href);
            o.put("gid", item.gid);
            o.put("token", item.token);
            o.put("tag", item.tag);
            o.put("value", item.value);
            arr.put(o);
        }
        return arr;
    }

    private JSONObject quickSearch(JSONObject p) throws Exception {
        JSONArray arr = new JSONArray();
        for (QuickSearch q : EhDB.getAllQuickSearch()) {
            JSONObject o = new JSONObject();
            o.put("id", q.id);
            o.put("name", q.name);
            o.put("mode", q.mode);
            o.put("category", q.category);
            o.put("keyword", q.keyword);
            o.put("advance", q.advanceSearch);
            o.put("minRating", q.minRating);
            o.put("pageFrom", q.pageFrom);
            o.put("pageTo", q.pageTo);
            arr.put(o);
        }
        return new JSONObject().put("items", arr);
    }

    private JSONObject quickSearchAdd(JSONObject p) throws Exception {
        QuickSearch q = new QuickSearch();
        q.name = p.optString("name");
        q.mode = p.optInt("mode");
        q.category = p.optInt("category");
        q.keyword = p.optString("keyword");
        q.advanceSearch = p.optInt("advance");
        q.minRating = p.optInt("minRating");
        q.pageFrom = p.optInt("pageFrom");
        q.pageTo = p.optInt("pageTo");
        q.time = System.currentTimeMillis();
        EhDB.insertQuickSearch(q);
        return quickSearch(p);
    }

    private JSONObject quickSearchDelete(JSONObject p) throws Exception {
        long id = p.optLong("id");
        for (QuickSearch q : EhDB.getAllQuickSearch()) {
            if (q.id != null && q.id == id) {
                EhDB.deleteQuickSearch(q);
                break;
            }
        }
        return quickSearch(p);
    }

    private JSONObject subscriptions() throws Throwable {
        String url = EhUrl.getMyTagsUrl();
        UserTagList list = EhEngine.getWatchedList(null, client(), url);
        JSONArray arr = new JSONArray();
        if (list != null && list.userTags != null) {
            for (UserTag t : list.userTags) {
                JSONObject o = new JSONObject();
                o.put("id", t.userTagId);
                o.put("name", t.tagName);
                o.put("watched", t.watched);
                o.put("hidden", t.hidden);
                o.put("color", t.color);
                o.put("weight", t.tagWeight);
                arr.put(o);
            }
        }
        return new JSONObject().put("items", arr);
    }

    private JSONObject subscriptionAction(JSONObject p) throws Throwable {
        String action = p.optString("action");
        String url = EhUrl.getMyTagsUrl();
        if ("add".equals(action)) {
            TagPushParam param = new TagPushParam();
            param.tagNameNew = p.optString("name");
            if (p.optBoolean("hidden")) param.tagHiddenNew = "on";
            else param.tagWatchNew = "on";
            param.tagColorNew = "";
            EhEngine.addTag(null, client(), url, param);
        } else if ("delete".equals(action)) {
            UserTag t = new UserTag();
            t.userTagId = p.optString("id");
            t.tagName = p.optString("name");
            EhEngine.deleteWatchedTag(null, client(), url, t);
        }
        return subscriptions();
    }

    // ---------- prefs ----------

    private JSONObject prefs(JSONObject p) throws Exception {
        SharedPreferences sp = PreferenceManager.getDefaultSharedPreferences(activity);
        JSONArray keys = p.optJSONArray("keys");
        JSONObject o = new JSONObject();
        if (keys != null) {
            for (int i = 0; i < keys.length(); i++) {
                String key = keys.optString(i);
                Object v = sp.getAll().get(key);
                if (v != null) o.put(key, v);
            }
        }
        return o;
    }

    private JSONObject prefSet(JSONObject p) throws Exception {
        SharedPreferences sp = PreferenceManager.getDefaultSharedPreferences(activity);
        String key = p.optString("key");
        String type = p.optString("type");
        SharedPreferences.Editor e = sp.edit();
        switch (type) {
            case "bool": e.putBoolean(key, p.optBoolean("value")); break;
            case "int": e.putInt(key, p.optInt("value")); break;
            case "long": e.putLong(key, p.optLong("value")); break;
            case "float": e.putFloat(key, (float) p.optDouble("value")); break;
            default: e.putString(key, p.optString("value")); break;
        }
        e.apply();
        return ok();
    }

    // ---------- reader page image ----------

    private JSONObject pageImage(JSONObject p) throws Throwable {
        String pageUrl = p.optString("pageUrl");
        long gid = p.optLong("gid");
        String token = p.optString("token");
        int index = p.optInt("index", -1);
        if (pageUrl.isEmpty() && index >= 0) {
            pageUrl = pageUrlCache.getOrDefault(index, "");
            if (pageUrl.isEmpty() && previewPerPage > 0) {
                int previewPage = index / previewPerPage;
                if (previewPage < Math.max(previewPagesTotal, 1)) {
                    JSONObject pp = new JSONObject();
                    pp.put("gid", gid);
                    pp.put("token", token);
                    pp.put("page", previewPage);
                    previews(pp);
                    pageUrl = pageUrlCache.getOrDefault(index, "");
                }
            }
        }
        if (pageUrl.isEmpty()) {
            throw new IllegalStateException("page url not resolved for index " + index);
        }
        GalleryPageParser.Result r = EhEngine.getGalleryPage(null, client(), pageUrl, gid, token);
        JSONObject o = new JSONObject();
        o.put("imageUrl", r.imageUrl);
        o.put("originImageUrl", r.originImageUrl);
        o.put("skipHathKey", r.skipHathKey);
        o.put("showKey", r.showKey);
        return o;
    }

    private JSONObject savePage(JSONObject p, boolean share) throws Exception {
        String url = p.optString("url");
        OkHttpClient imageClient = EhApplication.getImageOkHttpClient(activity);
        Request request = new Request.Builder().url(url)
                .header("Referer", EhUrl.getReferer()).build();
        File dir = new File(activity.getCacheDir(), "abyss-share");
        if (!dir.exists()) dir.mkdirs();
        String name = "page-" + System.currentTimeMillis() + ".jpg";
        File file = new File(dir, name);
        try (Response response = imageClient.newCall(request).execute()) {
            if (!response.isSuccessful() || response.body() == null) {
                throw new IllegalStateException("download failed " + response.code());
            }
            try (InputStream in = response.body().byteStream();
                 FileOutputStream out = new FileOutputStream(file)) {
                byte[] buf = new byte[8192];
                int n;
                while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            }
        }
        Uri uri = androidx.core.content.FileProvider.getUriForFile(activity,
                activity.getPackageName() + ".fileprovider", file);
        activity.runOnUiThread(() -> {
            Intent intent = new Intent(share ? Intent.ACTION_SEND : Intent.ACTION_VIEW);
            intent.setType("image/*");
            if (share) intent.putExtra(Intent.EXTRA_STREAM, uri);
            else intent.setData(uri);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            try {
                activity.startActivity(Intent.createChooser(intent, name));
            } catch (Exception ignored) {
            }
        });
        return new JSONObject().put("path", file.getAbsolutePath());
    }

    // ---------- native承接 / misc ----------

    private JSONObject openNative(JSONObject p) throws Exception {
        String target = p.optString("target");
        if ("signin".equals(target)) {
            // Native SignInScene is banned from the user path.
            return webLogin(p);
        }
        activity.runOnUiThread(() -> {
            Intent intent;
            switch (target) {
                case "settings":
                    intent = new Intent(activity, SettingsActivity.class);
                    break;
                case "main":
                case "downloads":
                case "favorites":
                case "history":
                case "subscriptions":
                case "toplist":
                case "quicksearch":
                case "detail":
                    intent = new Intent(activity, MainActivity.class);
                    intent.putExtra("abyss_scene", target);
                    if (p.has("gid")) {
                        intent.putExtra("abyss_gid", p.optLong("gid"));
                        intent.putExtra("abyss_token", p.optString("token"));
                    }
                    break;
                default:
                    try {
                        Class<?> cls = Class.forName(
                                "com.hippo.ehviewer.ui." + target);
                        intent = new Intent(activity, cls);
                    } catch (Exception e) {
                        return;
                    }
                    break;
            }
            activity.startActivity(intent);
        });
        return ok();
    }

    private JSONObject openReader(JSONObject p) throws Exception {
        GalleryInfo info = infoFrom(p);
        int page = p.optInt("page", -1);
        activity.runOnUiThread(() -> {
            Intent intent = new Intent(activity, GalleryActivity.class);
            intent.setAction(GalleryActivity.ACTION_EH);
            intent.putExtra(GalleryActivity.KEY_GALLERY_INFO, info);
            if (page >= 0) intent.putExtra(GalleryActivity.KEY_PAGE, page);
            activity.startActivity(intent);
        });
        return ok();
    }

    private JSONObject share(JSONObject p) throws Exception {
        String text = p.optString("text");
        activity.runOnUiThread(() -> {
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("text/plain");
            intent.putExtra(Intent.EXTRA_TEXT, text);
            activity.startActivity(Intent.createChooser(intent, text));
        });
        return ok();
    }

    private JSONObject browser(JSONObject p) throws Exception {
        String url = p.optString("url");
        activity.runOnUiThread(() -> {
            try {
                activity.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
            } catch (Exception ignored) {
            }
        });
        return ok();
    }

    private JSONObject copy(JSONObject p) throws Exception {
        String text = p.optString("text");
        activity.runOnUiThread(() -> {
            ClipboardManager cm = (ClipboardManager)
                    activity.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("ehviewer", text));
        });
        return ok();
    }

    void pickFile(String kind) {
        // Local archive/album import and image search are handled by the
        // native downloads/list scenes, which own the SAF flows.
        activity.runOnUiThread(() -> {
            Intent intent = new Intent(activity, MainActivity.class);
            intent.putExtra("abyss_scene",
                    "imageSearch".equals(kind) ? "main" : "downloads");
            activity.startActivity(intent);
        });
    }

    // ---------- json helpers ----------

    private GalleryInfo infoFrom(JSONObject p) {
        GalleryDetail d = lastDetail;
        if (d != null && d.gid == p.optLong("gid", -1)) return d;
        GalleryInfo info = new GalleryInfo();
        info.gid = p.optLong("gid");
        info.token = p.optString("token");
        info.title = p.optString("title");
        info.titleJpn = p.optString("titleJpn");
        info.thumb = p.optString("thumb");
        info.category = p.optInt("category");
        info.posted = p.optString("posted");
        info.uploader = p.optString("uploader");
        info.rating = (float) p.optDouble("rating");
        info.pages = p.optInt("pages");
        return info;
    }

    private JSONArray itemsJson(List<? extends GalleryInfo> list) throws Exception {
        JSONArray arr = new JSONArray();
        if (list != null) {
            for (GalleryInfo info : list) arr.put(itemJson(info));
        }
        return arr;
    }

    private JSONObject itemJson(GalleryInfo info) throws Exception {
        JSONObject o = new JSONObject();
        o.put("gid", info.gid);
        o.put("token", info.token);
        o.put("title", info.title);
        o.put("titleJpn", info.titleJpn);
        o.put("thumb", info.thumb);
        o.put("category", info.category);
        o.put("categoryName", EhUtils.getCategory(info.category));
        o.put("posted", info.posted);
        o.put("uploader", info.uploader);
        o.put("rating", info.rating);
        o.put("rated", info.rated);
        o.put("pages", info.pages);
        o.put("thumbWidth", info.thumbWidth);
        o.put("thumbHeight", info.thumbHeight);
        o.put("simpleLanguage", info.simpleLanguage);
        o.put("favoriteSlot", info.favoriteSlot);
        o.put("favoriteName", info.favoriteName);
        if (info.simpleTags != null) {
            JSONArray tags = new JSONArray();
            for (String t : info.simpleTags) tags.put(t);
            o.put("simpleTags", tags);
        }
        return o;
    }

    private Object field(Object target, String name) {
        try {
            java.lang.reflect.Field f = target.getClass().getDeclaredField(name);
            f.setAccessible(true);
            return f.get(target);
        } catch (Exception e) {
            return null;
        }
    }

    private String emptyToNull(String s) {
        return s == null || s.isEmpty() ? null : s;
    }
}
