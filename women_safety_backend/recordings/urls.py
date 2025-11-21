from django.urls import path
from .views import (
    StartRecording,
    UploadLocation,
    EndRecording,
    ListRecordings,
    RecordingDetail
)

urlpatterns = [
    path("", ListRecordings.as_view()),                       # GET /recordings/
    path("start/", StartRecording.as_view()),                 # POST /recordings/start/
    path("<int:id>/", RecordingDetail.as_view()),             # GET /recordings/<id>/
    path("<int:id>/location/", UploadLocation.as_view()),     # POST /recordings/<id>/location/
    path("<int:id>/end/", EndRecording.as_view()),            # POST /recordings/<id>/end/
]
