package org.delcom.pam_ifs23033_proyek1.helper

class ConstHelper {
    enum class RouteNames(val path: String) {
        AuthLogin(path = "auth/login"),
        AuthRegister(path = "auth/register"),
        Home(path = "home"),
        Profile(path = "profile"),
        Assets(path = "assets"),
        AssetsAdd(path = "assets/add"),
        AssetsDetail(path = "assets/{assetId}"),
        AssetsEdit(path = "assets/{assetId}/edit"),
    }
}