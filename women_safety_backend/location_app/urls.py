from django.urls import path
from .views import StartLiveSession, UpdateLiveSession, StopLiveSession

urlpatterns = [
    path("share/start", StartLiveSession.as_view()),   # POST
    path("share/update", UpdateLiveSession.as_view()), # POST
    path("share/stop", StopLiveSession.as_view()),     # POST
]
