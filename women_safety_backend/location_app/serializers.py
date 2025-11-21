from rest_framework import serializers
from .models import LiveSession, LiveLocationPoint

class LiveLocationPointSerializer(serializers.ModelSerializer):
    class Meta:
        model = LiveLocationPoint
        fields = ['id', 'lat', 'lng', 'timestamp']

class LiveSessionSerializer(serializers.ModelSerializer):
    points = LiveLocationPointSerializer(many=True, read_only=True)
    class Meta:
        model = LiveSession
        fields = ['id', 'user', 'started_at', 'ended_at', 'duration_seconds', 'is_active', 'points']
        read_only_fields = ['id', 'user', 'started_at', 'ended_at', 'points']
