package com.tu.launcher;

import android.content.Context;
import android.content.pm.ResolveInfo;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

public class AppsAdapter extends BaseAdapter {
    private static final int[] TILE_COLORS = {
            0xFFE6DFF5, 0xFFD8E8FF, 0xFFFFE0C2, 0xFFD5EAD5,
            0xFFF7D7E2, 0xFFFFF0B3, 0xFFCEEBEF, 0xFFE4D8CF
    };

    private final Context context;
    private final List<ResolveInfo> apps = new ArrayList<>();

    public AppsAdapter(Context context) {
        this.context = context;
    }

    public void setApps(List<ResolveInfo> apps) {
        this.apps.clear();
        this.apps.addAll(apps);
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return apps.size();
    }

    @Override
    public ResolveInfo getItem(int position) {
        return apps.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View row = convertView;
        ViewHolder holder;
        if (row == null) {
            row = LayoutInflater.from(context).inflate(R.layout.item_app, parent, false);
            holder = new ViewHolder();
            holder.icon = (RoundedIconView) row.findViewById(R.id.iconApp);
            holder.name = (TextView) row.findViewById(R.id.nameApp);
            row.setTag(holder);
        } else {
            holder = (ViewHolder) row.getTag();
        }

        ResolveInfo app = getItem(position);
        holder.icon.setImageDrawable(app.loadIcon(context.getPackageManager()));
        String packageName = app.activityInfo.packageName;
        holder.icon.setTileColor(TILE_COLORS[(packageName.hashCode() & 0x7fffffff) % TILE_COLORS.length]);
        holder.name.setText(app.loadLabel(context.getPackageManager()));
        return row;
    }

    private static class ViewHolder {
        RoundedIconView icon;
        TextView name;
    }
}
