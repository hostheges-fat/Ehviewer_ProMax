package com.hippo.ehviewer.ui.fragment;

import android.content.Context;
import android.util.AttributeSet;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.preference.Preference;
import androidx.preference.PreferenceViewHolder;

import com.hippo.ehviewer.R;

public class BasePreference extends Preference {
    private void initHeaderLayout() {
        setLayoutResource(R.layout.item_preference_header);
    }

    public BasePreference(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        initHeaderLayout();
    }

    public BasePreference(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initHeaderLayout();
    }

    public BasePreference(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        initHeaderLayout();
    }

    public BasePreference(@NonNull Context context) {
        super(context);
        initHeaderLayout();
    }

    @Override
    public void onBindViewHolder(@NonNull PreferenceViewHolder holder) {
        super.onBindViewHolder(holder);
        holder.itemView.setMinimumHeight(Math.round(72f * holder.itemView.getResources().getDisplayMetrics().density));
    }
}
