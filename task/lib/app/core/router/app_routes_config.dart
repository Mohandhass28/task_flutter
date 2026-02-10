import 'package:get/get.dart';
import 'package:task/app/presentation/auth/page/login_page.dart';
import 'package:task/app/presentation/auth/page/register_page.dart';
import 'package:task/app/presentation/root_page.dart';
import 'middleware/auth_middleware.dart';
part "router_name.dart";

class RouteManager {
  static final _authMiddleware = AuthMiddleware();

  static AuthMiddleware get getauthMiddleware => _authMiddleware;

  static List<GetPage> get pages => [
    GetPage(
      name: RouterName.ROOT,
      page: () => RootPage(),
      middlewares: [getauthMiddleware],
    ),
    GetPage(
      name: RouterName.REGISTER,
      page: () => RegisterPage(),
      middlewares: [getauthMiddleware],
    ),
    GetPage(
      name: RouterName.LOGIN,
      page: () => LoginPage(),
      middlewares: [getauthMiddleware],
    ),
  ];
}
