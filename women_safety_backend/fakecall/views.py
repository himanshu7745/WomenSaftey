from rest_framework.views import APIView
from rest_framework.permissions import IsAuthenticated
from rest_framework.response import Response
from rest_framework import status
from .models import FakeCallSetting
from .serializers import FakeCallSettingSerializer

class FakeCallSettingsView(APIView):
    permission_classes = [IsAuthenticated]

    def get(self, request):
        try:
            settings_obj = FakeCallSetting.objects.get(user=request.user)
            return Response(FakeCallSettingSerializer(settings_obj).data)
        except FakeCallSetting.DoesNotExist:
            # return defaults
            return Response({
                "caller_name": "",
                "caller_number": "",
                "timer_seconds": 30
            })

    def post(self, request):
        obj, created = FakeCallSetting.objects.get_or_create(user=request.user)
        serializer = FakeCallSettingSerializer(obj, data=request.data, partial=True)
        if serializer.is_valid():
            serializer.save()
            return Response({"success": True})
        return Response(serializer.errors, status=status.HTTP_400_BAD_REQUEST)

class FakeCallTriggerView(APIView):
    permission_classes = [IsAuthenticated]

    def post(self, request):
        # Minimal implementation: simply log + acknowledge. Actual "fake call" must be handled client-side or via telephony API.
        caller_name = request.data.get("caller_name", "")
        caller_number = request.data.get("caller_number", "")
        # You may schedule a job to place a call or push a scheduled action in the app.
        # For now, just record that it was requested.
        # Could store an event, or send push notification — left as future integration.
        return Response({"success": True})
