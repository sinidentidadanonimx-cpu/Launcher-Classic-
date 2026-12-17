package com.tu.launcher;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ComponentName;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.GridView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MainActivity extends Activity {
    private static final String PREFERENCES = "launcher_preferences";
    private static final String HIDDEN_APPS = "hidden_apps";

    private AppsAdapter appsAdapter;
    private GridView appsGrid;
    private EditText searchField;
    private TextView emptyState;
    private List<ResolveInfo> installedApps = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        appsGrid = (GridView) findViewById(R.id.appsGrid);
        appsAdapter = new AppsAdapter(this);
        appsGrid.setAdapter(appsAdapter);
        appsGrid.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                launchApp(appsAdapter.getItem(position));
            }
        });

        searchField = (EditText) findViewById(R.id.searchApps);
        emptyState = (TextView) findViewById(R.id.emptyState);
        Button chooseApps = (Button) findViewById(R.id.chooseApps);
        chooseApps.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showAppPicker();
            }
        });
        searchField.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                appsAdapter.filter(s.toString());
                updateEmptyState();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        Intent launcherIntent = new Intent(Intent.ACTION_MAIN);
        launcherIntent.addCategory(Intent.CATEGORY_LAUNCHER);

        final PackageManager packageManager = getPackageManager();
        List<ResolveInfo> apps = packageManager.queryIntentActivities(launcherIntent, 0);
        installedApps = new ArrayList<>();
        for (ResolveInfo app : apps) {
            if (app.activityInfo != null && !getPackageName().equals(app.activityInfo.packageName)) {
                installedApps.add(app);
            }
        }
        Collections.sort(installedApps, new Comparator<ResolveInfo>() {
            @Override
            public int compare(ResolveInfo first, ResolveInfo second) {
                return String.CASE_INSENSITIVE_ORDER.compare(
                        first.loadLabel(packageManager).toString(),
                        second.loadLabel(packageManager).toString()
                );
            }
        });

        refreshVisibleApps();
        updateEmptyState();
    }

    private void refreshVisibleApps() {
        Set<String> hiddenApps = getPreferences().getStringSet(HIDDEN_APPS, new HashSet<String>());
        List<ResolveInfo> visibleApps = new ArrayList<>();
        for (ResolveInfo app : installedApps) {
            if (!hiddenApps.contains(getAppId(app))) {
                visibleApps.add(app);
            }
        }
        appsAdapter.setApps(visibleApps);
    }

    private void showAppPicker() {
        final CharSequence[] labels = new CharSequence[installedApps.size()];
        final boolean[] checked = new boolean[installedApps.size()];
        final Set<String> hiddenApps = getPreferences().getStringSet(HIDDEN_APPS, new HashSet<String>());
        for (int i = 0; i < installedApps.size(); i++) {
            ResolveInfo app = installedApps.get(i);
            labels[i] = app.loadLabel(getPackageManager());
            checked[i] = !hiddenApps.contains(getAppId(app));
        }

        new AlertDialog.Builder(this)
                .setTitle(R.string.choose_apps_title)
                .setMultiChoiceItems(labels, checked, new DialogInterface.OnMultiChoiceClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which, boolean isChecked) {
                        checked[which] = isChecked;
                    }
                })
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(android.R.string.ok, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        Set<String> updatedHiddenApps = new HashSet<>();
                        for (int i = 0; i < installedApps.size(); i++) {
                            if (!checked[i]) {
                                updatedHiddenApps.add(getAppId(installedApps.get(i)));
                            }
                        }
                        getPreferences().edit().putStringSet(HIDDEN_APPS, updatedHiddenApps).apply();
                        refreshVisibleApps();
                        updateEmptyState();
                    }
                })
                .show();
    }

    private android.content.SharedPreferences getPreferences() {
        return getSharedPreferences(PREFERENCES, MODE_PRIVATE);
    }

    private String getAppId(ResolveInfo app) {
        return new ComponentName(app.activityInfo.packageName, app.activityInfo.name).flattenToString();
    }

    private void launchApp(ResolveInfo app) {
        Intent launchIntent = new Intent(Intent.ACTION_MAIN);
        launchIntent.addCategory(Intent.CATEGORY_LAUNCHER);
        launchIntent.setClassName(app.activityInfo.packageName, app.activityInfo.name);
        startActivity(launchIntent);
    }

    private void updateEmptyState() {
        boolean isEmpty = appsAdapter.getCount() == 0;
        appsGrid.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        emptyState.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        if (isEmpty && searchField.getText().length() > 0) {
            emptyState.setText(R.string.no_search_results);
        } else {
            emptyState.setText(R.string.no_apps);
        }
    }
}
