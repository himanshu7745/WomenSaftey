from django.urls import path
from .views import *

urlpatterns = [
    path("request-otp/", RequestOTP.as_view()),
    path("verify-otp/", VerifyOTP.as_view()),
    path("register/", RegisterUser.as_view()),
    path("set-password/", SetPassword.as_view()),

]
