from rest_framework.views import APIView
from rest_framework.permissions import IsAuthenticated
from rest_framework.response import Response
from rest_framework import status
from .models import LiveSession, LiveLocationPoint
from .serializers import LiveSessionSerializer, LiveLocationPointSerializer
from django.shortcuts import get_object_or_404

class StartLiveSession(APIView):
    permission_classes = [IsAuthenticated]

    def post(self, request):
        # optional: accept duration_seconds and friend ids
        duration = request.data.get("duration_seconds", None)
        session = LiveSession.objects.create(user=request.user, duration_seconds=duration)
        return Response({"session_id": session.id, "started_at": session.started_at})

class UpdateLiveSession(APIView):
    permission_classes = [IsAuthenticated]

    def post(self, request):
        session_id = request.data.get("session_id")
        lat = request.data.get("lat")
        lng = request.data.get("lng")

        if not session_id or lat is None or lng is None:
            return Response({"error": "session_id, lat and lng required"}, status=status.HTTP_400_BAD_REQUEST)

        session = get_object_or_404(LiveSession, id=session_id, user=request.user, is_active=True)

        point = LiveLocationPoint.objects.create(session=session, lat=float(lat), lng=float(lng))
        return Response(LiveLocationPointSerializer(point).data)

class StopLiveSession(APIView):
    permission_classes = [IsAuthenticated]

    def post(self, request):
        session_id = request.data.get("session_id")
        if not session_id:
            return Response({"error": "session_id required"}, status=status.HTTP_400_BAD_REQUEST)
        session = get_object_or_404(LiveSession, id=session_id, user=request.user)
        session.stop()
        return Response({"success": True, "ended_at": session.ended_at})
