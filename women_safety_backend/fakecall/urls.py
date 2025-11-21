from django.urls import path
from .views import FakeCallSettingsView, FakeCallTriggerView

urlpatterns = [
    path("settings/", FakeCallSettingsView.as_view()),   # GET, POST
    path("trigger/", FakeCallTriggerView.as_view()),     # POST
]
