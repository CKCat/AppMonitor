package com.cat.appmonitor;

import android.Manifest;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.v7.app.AppCompatActivity;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ListView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.cat.appmonitor.ui.AppInfo;
import com.cat.appmonitor.ui.ClearEditText;
import com.cat.appmonitor.ui.PackageInfoAdapter;
import com.cat.appmonitor.util.FileIOUtils;
import com.cat.appmonitor.util.PermissionUtil;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;

/**
 * https://github.com/FunnyParty/AppMonitor
 */
public class MainActivity extends AppCompatActivity implements AdapterView.OnItemClickListener {

    private List<String> selected;
    private List<AppInfo> appInfoList;
    private boolean[] isSeleted;
    private TextView tv_selects;
    private String select_apps = "";
    private SharedPreferences pkgsPref;
    private PackageInfoAdapter packgaeAdapter;
    private ClearEditText et_search;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
       setContentView(R.layout.process_list);

        // 当android版本高于M时需要添加权限检测
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M){
            PermissionUtil.addPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE);
            PermissionUtil.addPermission(Manifest.permission.READ_EXTERNAL_STORAGE);
            PermissionUtil.checkPermission(this,100);
        }else {
            pkgsPref = this.getSharedPreferences("pkgs", Context.MODE_WORLD_READABLE);
        }

        Button save = (Button) findViewById(R.id.saveButton);
        Button exit = (Button) findViewById(R.id.exitButton);
        tv_selects = findViewById(R.id.select_pkg);
        et_search = (ClearEditText) findViewById(R.id.et_search);
        ListView packageList = (ListView) findViewById(R.id.packageList);
        appInfoList = new ArrayList<AppInfo>();
        selected = new ArrayList<String>();

        // 获取非系统应用
        getPkgList();

        // 加载已选中应用
        loadInit();

        packgaeAdapter = new PackageInfoAdapter(this, appInfoList, isSeleted);
        packageList.setAdapter(packgaeAdapter);
        packageList.setOnItemClickListener(this);
        packageList.setAlwaysDrawnWithCacheEnabled(true);
        intiEditView();

        tv_selects.setText(select_apps);
        save.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                whichSelect(appInfoList, isSeleted);
                saveData(selected);
                tv_selects.setText(select_apps);
                Toast.makeText(MainActivity.this.getApplicationContext(), "monitor begin", Toast.LENGTH_SHORT).show();
            }
        });

        exit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });

    }



    private void saveData(List<String> selectedApp)
        {
            try
            {

                select_apps = "";
                for (String app:selectedApp){
                    app += "\n";
                    select_apps += app;
                }
                FileIOUtils.writeFileFromString(Config.SD_SETTING_FILE, select_apps, false);
                if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    Config.createfile();
                    FileIOUtils.writeFileFromString(Config.SETTING_FILE, select_apps, false);
                }else {
                    //适配android4.4
                    SharedPreferences.Editor edit = pkgsPref.edit();
                    edit.clear();
                    edit.putStringSet("pkgs", new HashSet<String>(selectedApp));
                    edit.apply();
                }

            } catch (Throwable e)
            {
                System.out.println(e.getMessage());
            }
        }

        //初始化
        public void loadInit() {
            isSeleted = new boolean[appInfoList.size()];
            String pkgs = FileIOUtils.readFile2String(Config.SD_SETTING_FILE);

            select_apps = "";
            if (pkgs != null){
                HashSet<String> sets = new HashSet<String>();
                String[] apps = pkgs.split("\n");
                Collections.addAll(sets, apps);

                for (AppInfo appinfo : appInfoList) {
                    if (sets.contains(appinfo.getPkgName())) {
                        appinfo.setSelect(true);
                        int i = appInfoList.indexOf(appinfo);
                        isSeleted[i] = true;
                        select_apps += appinfo.getPkgName();
                        select_apps += "\n";
                    }
                }
            }
        }

    //获取所有的APP包名信息
    public void getPkgList() {
        PackageManager packManager = this.getPackageManager();
        List<PackageInfo> packageInfoList = packManager.getInstalledPackages(0);

        for (int i = 0; i < packageInfoList.size(); i++) {

            PackageInfo packageInfo = packageInfoList.get(i);
            // 过滤系统应用
            if ((packageInfo.applicationInfo.flags  & (ApplicationInfo.FLAG_SYSTEM | ApplicationInfo.FLAG_UPDATED_SYSTEM_APP)) == 1)
                continue;

            AppInfo appInfo = new AppInfo();
            appInfo.setAppIcon(packManager
                    .getApplicationIcon(packageInfo.applicationInfo));
            appInfo.setAppLabel(packManager.getApplicationLabel(
                    packageInfo.applicationInfo).toString());
            appInfo.setPkgName(packageInfo.applicationInfo.packageName);
            appInfo.setSelect(false);
            appInfoList.add(appInfo);
        }

        //按包名排序
        Collections.sort(this.appInfoList, new Comparator<AppInfo>() {
            public int compare(AppInfo lhs, AppInfo rhs) {
                return lhs.getPkgName().compareTo(rhs.getPkgName());
            }
        });
    }

    //将选中的APP保存起来
    public void whichSelect(List<AppInfo> appInfo, boolean[] selected) {
        this.selected.clear();
        for (int i = 0; i < selected.length; i++) {
            if (selected[i]) {
                this.selected.add(appInfo.get(i).getPkgName());
            }
        }
    }

    //将选中的app设置为以选中
    @Override
    public void onItemClick(AdapterView<?> arg0, View view, int position, long arg3) {
        appInfoList = packgaeAdapter.getPackageInfo();
        //String pkgName = appInfoList.get(position).getPkgName();
        isSeleted = new boolean[appInfoList.size()];
        RelativeLayout lr = (RelativeLayout) view;
        CheckBox tmp = (CheckBox) lr.getChildAt(3);
        tmp.toggle();
        isSeleted[position] = tmp.isChecked();
    }



    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        selected.clear();
        saveData(selected);
        for (int i = 0; i< isSeleted.length; i++){
            isSeleted[i] = false;
        }
        return true;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        PermissionUtil.handlePermissionResult(this,requestCode,permissions,grantResults);
    }

    private void intiEditView() {
        et_search.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                packgaeAdapter.getFilter().filter(s);
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });
    }

}
