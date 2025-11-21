from rest_framework import serializers
from .models import User

class RegisterSerializer(serializers.ModelSerializer):
    class Meta:
        model = User
        fields = ['phone', 'name', 'gender', 'password']
        extra_kwargs = {
            'password': {'write_only': True}
        }
