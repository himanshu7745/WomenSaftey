from rest_framework.views import APIView
from rest_framework.permissions import IsAuthenticated
from rest_framework.response import Response
from .models import SOSEvent

class TriggerSOS(APIView):
    permission_classes = [IsAuthenticated]

    def post(self, request):
        data = request.data
        sos = SOSEvent.objects.create(
            user=request.user,
            lat=data["location"]["lat"],
            lng=data["location"]["lng"],
            message=data["message"]
        )
        return Response({"success": True})
