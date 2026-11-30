package com.codecoach.app.navigation;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

import com.codecoach.app.MainActivity;
import com.codecoach.app.R;
import com.codecoach.app.authentication.LoginActivity;
public class AppNavigator {

    public static void open(Context from, Class<?> screen){
        try{
            from.startActivity(new Intent(from,screen));
        } catch (ActivityNotFoundException e){
            Toast.makeText(from,from.getString(R.string.error_screen_missing),
                    Toast.LENGTH_SHORT).show();
        }
    }

    public static void goToHome(Activity from){
        from.startActivity(new Intent(from, MainActivity.class));
        from.finish();
    }

    public static void goToLogin(Activity from){
        from.startActivity(new Intent(from, LoginActivity.class));
        from.finish();
    }
}
