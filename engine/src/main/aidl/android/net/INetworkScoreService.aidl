package android.net;

import android.net.ScoredNetwork;

interface INetworkScoreService { // 4.1.2

    boolean clearScores();
    void disableScoring();
    String getActiveScorerPackage();
    boolean setActiveScorer(String str);
    boolean updateScores(in ScoredNetwork[] scoredNetworkArr);
}