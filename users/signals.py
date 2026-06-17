import logging

from django.db.models.signals import post_save
from django.dispatch import receiver
from django.conf import settings
from .models import UsageCounter, UserSubscription, SubscriptionPlan

logger = logging.getLogger(__name__)

User = settings.AUTH_USER_MODEL


@receiver(post_save, sender=User)
def create_user_related_objects(sender, instance, created, **kwargs):
    """
    При создании пользователя автоматически создаём:
    - UsageCounter (счётчик запросов)
    - UserSubscription (бесплатный тариф)
    - UserSetting (настройки по умолчанию)
    """
    if created:
        # Счётчик использования
        UsageCounter.objects.get_or_create(user=instance)

        # Бесплатная подписка
        free_plan = SubscriptionPlan.objects.filter(plan_type='free').first()
        if free_plan:
            UserSubscription.objects.get_or_create(
                user=instance,
                defaults={'plan': free_plan}
            )
        else:
            logger.warning(
                'Free subscription plan not found; '
                'user %s created without a subscription',
                instance.pk,
            )

        # Настройки пользователя (из другого приложения)
        try:
            from ai_settings.models import UserSetting
            UserSetting.objects.get_or_create(user=instance)
        except ImportError:
            logger.debug('ai_settings app not installed, skipping UserSetting creation')
        except Exception:
            logger.exception(
                'Failed to create UserSetting for user %s', instance.pk
            )
