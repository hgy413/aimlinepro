package com.aimline.pro.client.hook.proxies.task;

//
// Created by Swift Gan on 2019/3/18.
//
public class MethodProxies {
    static class GetAppTasksInAtm extends com.aimline.pro.client.hook.proxies.am.MethodProxies.GetAppTasks { }    // todo ludashi add
    static class GetCallingActivityInAtm extends com.aimline.pro.client.hook.proxies.am.MethodProxies.GetCallingActivity {}
    static class GetCallingPackageInAtm extends com.aimline.pro.client.hook.proxies.am.MethodProxies.GetCallingPackage {}
    static class GetTasksInAtm extends com.aimline.pro.client.hook.proxies.am.MethodProxies.GetTasks {}
    static class OverridePendingTransitionInAtm extends com.aimline.pro.client.hook.proxies.am.MethodProxies.OverridePendingTransition { } // todo ludashi add
    static class SetTaskDescriptionInAtm extends com.aimline.pro.client.hook.proxies.am.MethodProxies.SetTaskDescription {}
    static class ShouldUpRecreateTaskInAtm extends com.aimline.pro.client.hook.proxies.am.MethodProxies.ShouldUpRecreateTask {} // 4.0.2
    static class StartActivitiesInAtm extends com.aimline.pro.client.hook.proxies.am.MethodProxies.StartActivities {}
    static class StartActivityAndWaitInAtm extends com.aimline.pro.client.hook.proxies.am.MethodProxies.StartActivityAndWait {}
    static class StartActivityAsUserInAtm extends com.aimline.pro.client.hook.proxies.am.MethodProxies.StartActivityAsUser {}
    static class StartActivityInAtm extends com.aimline.pro.client.hook.proxies.am.MethodProxies.StartActivity {}
    static class StartActivityIntentSenderInAtm extends com.aimline.pro.client.hook.proxies.am.MethodProxies.StartActivityIntentSender {}
    static class StartActivityWithConfigInAtm extends com.aimline.pro.client.hook.proxies.am.MethodProxies.StartActivityWithConfig {}
}
