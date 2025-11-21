from rest_framework import serializers
from .models import Recording, RecordingMedia

class RecordingMediaSerializer(serializers.ModelSerializer):
    class Meta:
        model = RecordingMedia
        fields = ['id', 'type', 'url', 'lat', 'lng', 'timestamp']

class RecordingSerializer(serializers.ModelSerializer):
    media = RecordingMediaSerializer(many=True, read_only=True)

    class Meta:
        model = Recording
        fields = ['id', 'user', 'started_at', 'ended_at', 'notes', 'media']
        read_only_fields = ['id', 'user', 'media']
