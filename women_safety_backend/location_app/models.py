from django.db import models
from django.conf import settings
from django.utils import timezone

class LiveSession(models.Model):
    user = models.ForeignKey(settings.AUTH_USER_MODEL, on_delete=models.CASCADE, related_name='live_sessions')
    started_at = models.DateTimeField(auto_now_add=True)
    ended_at = models.DateTimeField(null=True, blank=True)
    duration_seconds = models.IntegerField(null=True, blank=True)  # optional intended duration
    is_active = models.BooleanField(default=True)

    def stop(self):
        self.ended_at = timezone.now()
        self.is_active = False
        if self.started_at and self.ended_at:
            self.duration_seconds = int((self.ended_at - self.started_at).total_seconds())
        self.save()

class LiveLocationPoint(models.Model):
    session = models.ForeignKey(LiveSession, on_delete=models.CASCADE, related_name='points')
    lat = models.FloatField()
    lng = models.FloatField()
    timestamp = models.DateTimeField(auto_now_add=True)
