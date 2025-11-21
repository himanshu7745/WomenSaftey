from rest_framework.views import APIView
from rest_framework.permissions import IsAuthenticated
from rest_framework.response import Response
from .models import Friend

class AddFriend(APIView):
    permission_classes = [IsAuthenticated]

    def post(self, request):
        Friend.objects.create(
            user=request.user,
            friend_phone=request.data["phone"]
        )
        return Response({"success": True})

class ListFriends(APIView):
    permission_classes = [IsAuthenticated]

    def get(self, request):
        friends = Friend.objects.filter(user=request.user).values()
        return Response(list(friends))

class SetSOS(APIView):
    permission_classes = [IsAuthenticated]

    def post(self, request, id):
        fr = Friend.objects.get(id=id)
        fr.is_sos = request.data["is_sos"]
        fr.save()
        return Response({"success": True})
