package com.lifelink.app.session;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.lifelink.app.models.Role;
import com.lifelink.app.models.User;
import com.lifelink.app.network.dto.response.LoginResponse;

public class SessionManager {

    private static final String PREF_NAME = "LifeLinkApp";
    private static final String IS_LOGGED_IN = "isLoggedIn";
    private static final String KEY_USER = "user_profile"; // Pour l'objet utilisateur complet
    private static final String KEY_AUTH_TOKEN = "auth_token";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_USER_ROLE = "user_role";
    private static final String KEY_USER_EMAIL = "user_email";
    private static final String KEY_USER_USERNAME = "user_username";
    private static final String KEY_HOSPITAL_ID = "hospital_id";

    private final SharedPreferences pref;
    private final SharedPreferences.Editor editor;
    private final Gson gson;

    public SessionManager(Context context) {
        this.pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        this.editor = pref.edit();
        this.gson = new Gson();
    }
    public void saveHospitalId(Integer hospitalId) {
        if (hospitalId != null) {
            editor.putInt(KEY_HOSPITAL_ID, hospitalId);
            editor.commit();
        }
    }
    public int getHospitalId() {
        return pref.getInt(KEY_HOSPITAL_ID, 1);
    }

    /**
     * Sauvegarde les infos de connexion de l'utilisateur.
     * Normalise le rôle en majuscules pour éviter les erreurs avec Role.valueOf().
     */
    public void loginUser(LoginResponse loginResponse) {
        editor.putBoolean(IS_LOGGED_IN, true);
        editor.putString(KEY_AUTH_TOKEN, loginResponse.getToken());
        editor.putInt(KEY_USER_ID, loginResponse.getId());

        // Normalisation du rôle en majuscules
        if (loginResponse.getRole() != null) {
            editor.putString(KEY_USER_ROLE, loginResponse.getRole().toUpperCase());
        }

        editor.putString(KEY_USER_EMAIL, loginResponse.getEmail());
        editor.putString(KEY_USER_USERNAME, loginResponse.getUsername());
        editor.commit();
    }

    /**
     * Sauvegarde l'objet utilisateur complet dans les SharedPreferences
     */
    public void saveUser(User user) {
        String userJson = gson.toJson(user);
        editor.putString(KEY_USER, userJson);
        editor.commit();
        if (user.getHospitalId() != null) {
            editor.putInt(KEY_HOSPITAL_ID, user.getHospitalId());
        } else {
            editor.putInt(KEY_HOSPITAL_ID, -1);
        }

    }

    public String getAuthToken() {
        return pref.getString(KEY_AUTH_TOKEN, null);
    }

    public boolean isLoggedIn() {
        return pref.getBoolean(IS_LOGGED_IN, false);
    }

    /**
     * Retourne l'utilisateur courant
     */
    public User getCurrentUser() {
        String userJson = pref.getString(KEY_USER, null);
        if (userJson != null) {
            return gson.fromJson(userJson, User.class);
        }
        return null;
    }

    /**
     * Retourne le rôle de l'utilisateur courant, ou null si inexistant
     */
    public Role getCurrentUserRole() {
        String roleName = pref.getString(KEY_USER_ROLE, null);
        if (roleName == null) {
            return null;
        }

        try {
            return Role.valueOf(roleName.toUpperCase()); // Toujours majuscules
        } catch (IllegalArgumentException e) {
            // Rôle non reconnu, retourner null pour éviter les crashs
            return null;
        }
    }

    public int getUserId() {
        return pref.getInt(KEY_USER_ID, -1);
    }

    public String getUserEmail() {
        return pref.getString(KEY_USER_EMAIL, null);
    }

    public String getUsername() {
        return pref.getString(KEY_USER_USERNAME, null);
    }

    /**
     * Déconnexion complète de l'utilisateur
     */
    public void logoutUser() {
        editor.clear();
        editor.commit();
    }
}
