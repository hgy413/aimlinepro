package com.aimline.pro.client.hook.proxies.system;

import android.net.INetworkScoreService;
import android.net.ScoredNetwork;
import android.os.RemoteException;

import com.aimline.pro.client.hook.base.BinderInvocationProxy;

import mirror.android.os.ServiceManager;

public class NetworkScoreStub extends BinderInvocationProxy { // 4.1.2

    private static final String SERVICE_NAME = "network_score";

    public NetworkScoreStub() {
        super(new EmptyNetworkScore(), SERVICE_NAME);
    }

    @Override
    public void inject() throws Throwable {
        if (ServiceManager.checkService.call(SERVICE_NAME) == null) {
            super.inject();
        }
    }

    static class EmptyNetworkScore extends INetworkScoreService.Stub {

        @Override
        public boolean clearScores() throws RemoteException {
            return true;
        }

        @Override
        public void disableScoring() throws RemoteException {

        }

        @Override
        public String getActiveScorerPackage() throws RemoteException {
            return null;
        }

        @Override
        public boolean setActiveScorer(String str) throws RemoteException {
            return true;
        }

        @Override
        public boolean updateScores(ScoredNetwork[] scoredNetworkArr) throws RemoteException {
            return true;
        }
    }
}
