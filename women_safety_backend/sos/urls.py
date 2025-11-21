from django.urls import path
from .views import TriggerSOS

urlpatterns = [
    path("trigger/", TriggerSOS.as_view()),
]
