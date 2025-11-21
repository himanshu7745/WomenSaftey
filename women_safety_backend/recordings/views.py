from rest_framework.views import APIView
from rest_framework.permissions import IsAuthenticated
from rest_framework.response import Response
from rest_framework import status
from django.utils import timezone
from django.shortcuts import get_object_or_404
from .models import Recording, RecordingMedia
from .serializers import RecordingSerializer, RecordingMediaSerializer


class StartRecording(APIView):
    permission_classes = [IsAuthenticated]

    def post(self, request):
        notes = request.data.get("notes", "")

        rec = Recording.objects.create(
            user=request.user,
            started_at=timezone.now(),
            notes=notes
        )

        return Response({
            "success": True,
            "recording_id": rec.id
        })
        

class UploadLocation(APIView):
    permission_classes = [IsAuthenticated]

    def post(self, request, id):
        rec = get_object_or_404(Recording, id=id, user=request.user)

        lat = request.data.get("lat")
        lng = request.data.get("lng")

        if lat is None or lng is None:
            return Response({"error": "lat and lng required"}, status=400)

        point = RecordingMedia.objects.create(
            recording=rec,
            type="location",
            lat=float(lat),
            lng=float(lng),
            timestamp=timezone.now()
        )

        return Response(RecordingMediaSerializer(point).data)
        
class EndRecording(APIView):
    permission_classes = [IsAuthenticated]

    def post(self, request, id):
        rec = get_object_or_404(Recording, id=id, user=request.user)
        rec.ended_at = timezone.now()
        rec.save()

        return Response({"success": True, "ended_at": rec.ended_at})

class ListRecordings(APIView):
    permission_classes = [IsAuthenticated]

    def get(self, request):
        recs = Recording.objects.filter(user=request.user).order_by("-started_at")
        return Response(RecordingSerializer(recs, many=True).data)

class RecordingDetail(APIView):
    permission_classes = [IsAuthenticated]

    def get(self, request, id):
        rec = get_object_or_404(Recording, id=id, user=request.user)
        return Response(RecordingSerializer(rec).data)
