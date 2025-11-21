from django.db import models
from django.conf import settings

class FakeCallSetting(models.Model):
    user = models.OneToOneField(settings.AUTH_USER_MODEL, on_delete=models.CASCADE, related_name='fakecall_setting')
    caller_name = models.CharField(max_length=100, blank=True)
    caller_number = models.CharField(max_length=20, blank=True)
    timer_seconds = models.IntegerField(default=30)

    def __str__(self):
        return f"FakeCallSetting({self.user})"
