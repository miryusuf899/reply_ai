from rest_framework.permissions import BasePermission


class SubscriptionPermission(BasePermission):
    """Base class for subscription-based permission checks."""
    message = ''

    def _check_subscription(self, user):
        raise NotImplementedError

    def has_permission(self, request, view):
        if not request.user.is_authenticated:
            return False
        try:
            return self._check_subscription(request.user)
        except Exception:
            return False


class HasActiveSubscription(SubscriptionPermission):
    """Проверяет что у пользователя есть активная подписка"""
    message = 'Требуется активная подписка'

    def _check_subscription(self, user):
        return user.subscription.is_active


class CanSaveFavorites(SubscriptionPermission):
    """Проверяет что тариф позволяет сохранять избранное"""
    message = 'Ваш тариф не поддерживает избранное. Обновите подписку.'

    def _check_subscription(self, user):
        return user.subscription.plan.can_save_favorites


class CanUseTranslation(SubscriptionPermission):
    """Проверяет что тариф позволяет использовать перевод"""
    message = 'Ваш тариф не поддерживает перевод. Обновите подписку.'

    def _check_subscription(self, user):
        return user.subscription.plan.can_use_translation


class CanChooseTone(SubscriptionPermission):
    """Проверяет что тариф позволяет выбирать тон"""
    message = 'Ваш тариф не поддерживает выбор тона. Обновите подписку.'

    def _check_subscription(self, user):
        return user.subscription.plan.can_choose_tone


class WithinDailyLimit(SubscriptionPermission):
    """Проверяет что пользователь не превысил дневной лимит"""
    message = 'Дневной лимит запросов исчерпан. Попробуйте завтра.'

    def _check_subscription(self, user):
        usage = user.usage
        limit = user.subscription.plan.daily_request_limit
        return usage.daily_count < limit
