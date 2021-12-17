package com.aimline.pro.client.stub;

import android.accounts.Account;
import android.accounts.AccountManagerCallback;
import android.accounts.AccountManagerFuture;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Parcelable;

import com.aimline.pro.R;
import com.aimline.pro.client.ipc.VAccountManager;
import com.aimline.pro.client.ipc.VActivityManager;
import com.aimline.pro.helper.utils.ComponentUtils;
import com.aimline.pro.helper.utils.VLog;

import java.util.HashSet;

public class GoogleLoginAccountActivity extends Activity implements AccountManagerCallback<Bundle> {
    private static final String TAG = "GoogleLoginAccount";
    private Parcelable[] accounts;
    private int userId = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        requestWindowFeature(1);
        addAccount("com.google");
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_google_account_login);
    }

    protected void addAccount(String accountType) {
        VLog.e(TAG, "runAddAccountForAuthenticator: " + accountType);
        Intent intent = getIntent();
        if (intent != null) {
            Bundle addAccountOptions = intent.getBundleExtra("addAccountOptions");
            String[] requiredFeatures = intent.getStringArrayExtra("addAccountRequiredFeatures");
            String authTokenType = intent.getStringExtra("authTokenType");
            userId = intent.getIntExtra("user.id", 0);
            VAccountManager.get().addAccount(userId, accountType, authTokenType, requiredFeatures, addAccountOptions, null, this, null);
        }
    }

    @SuppressLint("WrongConstant")
    @Override
    public void run(AccountManagerFuture<Bundle> future) {
        try {
            Intent intent = future.getResult().getParcelable("intent");
            if (intent != null) {
                VLog.e(TAG, "run intent %s:%s", new Object[]{intent, ComponentUtils.getBundleExtras(intent)});
                this.accounts = VAccountManager.get().getAccounts(this.userId, null);
                intent.setFlags(intent.getFlags() & 0xEFFFFFFF);
                VActivityManager.get().startActivity(intent, 0, 2, mirror.android.app.Activity.getToken(this));
                this.finish();
            }
        } catch (Throwable e) {
            this.finish();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        Bundle bundle = data == null ? null : data.getExtras();
        VLog.e(TAG, "GoogleLoginAccountActivity.onActivityResult(reqCode=" + requestCode + ", resCode=" + resultCode + ", extras=" + bundle + ")");

        if (resultCode == 0) {
            this.setResult(0);
            this.finish();
            return;
        }

        String accountType;
        String authAccount;

        if (resultCode == -1) {
            if (requestCode == 2) {
                if (data == null) {
                    authAccount = null;
                    accountType = null;
                } else {
                    authAccount = data.getStringExtra("authAccount");
                    accountType = data.getStringExtra("accountType");
                }

                if (authAccount == null || accountType == null) {
                    Account[] currentAccounts = VAccountManager.get().getAccounts(this.userId, null);
                    HashSet v3 = new HashSet();
                    Parcelable[] accounts_1 = this.accounts;
                    int v6;
                    for (v6 = 0; v6 < accounts_1.length; ++v6) {
                        v3.add(accounts_1[v6]);
                    }

                    int v5;
                    for (v5 = 0; v5 < currentAccounts.length; ++v5) {
                        Account v6_1 = currentAccounts[v5];
                        if (!v3.contains(v6_1)) {
                            authAccount = v6_1.name;
                            accountType = v6_1.type;
                            break;
                        }
                    }
                }

                if (authAccount != null || accountType != null) {
                    setResultAndFinish(authAccount, accountType);
                    return;
                }
            }

            VLog.e(TAG, "GoogleLoginAccountActivity.onActivityResult: unable to find added account, pretending the request was canceled");
        }

        VLog.e(TAG, "GoogleLoginAccountActivity.onActivityResult: canceled");
        this.setResult(0);
        this.finish();
    }

    private void setResultAndFinish(String authAccount, String accountType) {
        Bundle bundle = new Bundle();
        bundle.putString("authAccount", authAccount);
        bundle.putString("accountType", accountType);
        this.setResult(-1, new Intent().putExtras(bundle));
        VLog.e(TAG, "GoogleLoginAccountActivity.setResultAndFinish: selected account " + authAccount + ", " + accountType);
        this.finish();
    }
}
