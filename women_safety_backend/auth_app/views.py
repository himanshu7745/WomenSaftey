from rest_framework.views import APIView
from rest_framework.response import Response
from rest_framework_simplejwt.tokens import RefreshToken
from django.utils import timezone
from .models import User, OTP
from .utils import generate_otp
from datetime import timedelta
from rest_framework.permissions import AllowAny


class RequestOTP(APIView):
    def post(self, request):
        phone = request.data["phone"]
        otp = generate_otp()

        OTP.objects.create(
            phone=phone,
            otp_code=otp,
        )

        print("DEBUG OTP:", otp)   # Replace with SMS API later
        return Response({"success": True})

class VerifyOTP(APIView):
    def post(self, request):
        phone = request.data["phone"]
        otp = request.data["otp"]

        latest = OTP.objects.filter(phone=phone).last()
        if not latest or latest.otp_code != otp:
            return Response({"error": "Invalid OTP"}, status=400)

        user, created = User.objects.get_or_create(phone=phone)
        refresh = RefreshToken.for_user(user)

        return Response({
            "access": str(refresh.access_token),
            "refresh": str(refresh),
            "new_user": created
        })

class RegisterUser(APIView):
    permission_classes = [AllowAny]

    def post(self, request):
        phone = request.data.get("phone")
        name = request.data.get("name")
        gender = request.data.get("gender")

        if not phone:
            return Response({"detail": "Phone is required"}, status=400)

        user, created = User.objects.get_or_create(phone=phone)

        user.name = name
        user.gender = gender
        user.save()

        return Response({"success": True}, status=200)

class SetPassword(APIView):
    def post(self, request):
        phone = request.data.get("phone")
        password = request.data.get("password")

        if not phone or not password:
            return Response({"error": "Missing fields"}, status=400)

        user = User.objects.filter(phone=phone).first()
        if not user:
            return Response({"error": "User not found"}, status=404)

        user.set_password(password)
        user.save()

        return Response({"success": True}, status=200)
