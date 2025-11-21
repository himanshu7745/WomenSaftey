from django.db import models
from django.conf import settings

class Recording(models.Model):
    user = models.ForeignKey(settings.AUTH_USER_MODEL, on_delete=models.CASCADE)
    started_at = models.DateTimeField()
    ended_at = models.DateTimeField(null=True, blank=True)
    notes = models.TextField(null=True, blank=True)

    def __str__(self):
        return f"Recording {self.id} by {self.user}"

class RecordingMedia(models.Model):
    RECORDING_MEDIA_TYPES = (
        ('audio', 'Audio'),
        ('photo', 'Photo'),
        ('location', 'Location'),
    )
    recording = models.ForeignKey(Recording, on_delete=models.CASCADE, related_name='media')
    type = models.CharField(max_length=20, choices=RECORDING_MEDIA_TYPES)
    url = models.URLField(null=True, blank=True)
    lat = models.FloatField(null=True, blank=True)
    lng = models.FloatField(null=True, blank=True)
    timestamp = models.DateTimeField()

    def __str__(self):
        return f"{self.type} for rec {self.recording_id}"
