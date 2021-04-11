package com.lody.virtual.client.hook.proxies.task;

//
// Created by Swift Gan on 2019/3/18.
//
public class MethodProxies {
    static class GetAppTasksInAtm extends com.lody.virtual.client.hook.proxies.am.MethodProxies.GetAppTasks { }    // todo ludashi add
    static class GetCallingActivityInAtm extends com.lody.virtual.client.hook.proxies.am.MethodProxies.GetCallingActivity {}
    static class GetCallingPackageInAtm extends com.lody.virtual.client.hook.proxies.am.MethodProxies.GetCallingPackage {}
    static class GetTasksInAtm extends com.lody.virtual.client.hook.proxies.am.MethodProxies.GetTasks {}
    static class OverridePendingTransitionInAtm extends com.lody.virtual.client.hook.proxies.am.MethodProxies.OverridePendingTransition { } // todo ludashi add
    static class SetTaskDescriptionInAtm extends com.lody.virtual.client.hook.proxies.am.MethodProxies.SetTaskDescription {}
    static class StartActivitiesInAtm extends com.lody.virtual.client.hook.proxies.am.MethodProxies.StartActivities {}
    static class StartActivityAndWaitInAtm extends com.lody.virtual.client.hook.proxies.am.MethodProxies.StartActivityAndWait {}
    static class StartActivityAsUserInAtm extends com.lody.virtual.client.hook.proxies.am.MethodProxies.StartActivityAsUser {}
    static class StartActivityInAtm extends com.lody.virtual.client.hook.proxies.am.MethodProxies.StartActivity {}
    static class StartActivityIntentSenderInAtm extends com.lody.virtual.client.hook.proxies.am.MethodProxies.StartActivityIntentSender {}
    static class StartActivityWithConfigInAtm extends com.lody.virtual.client.hook.proxies.am.MethodProxies.StartActivityWithConfig {}
}
