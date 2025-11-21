from django.urls import path
from .views import *

urlpatterns = [
    path("add/", AddFriend.as_view()),
    path("", ListFriends.as_view()),
    path("<int:id>/sos/", SetSOS.as_view()),
]
