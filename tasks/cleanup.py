import logging

from celery import shared_task
from django.utils import timezone
from datetime import date

logger = logging.getLogger(__name__)


@shared_task(name='cleanup.delete_old_chats')
def delete_old_chats():
    """
    Удаляет сессии у которых истёк срок хранения.
    Запускается каждые 24 часа через Celery Beat.
    Избранные сессии (is_favorite=True) не трогаем.
    """
    from chats.models import ChatSession

    now = timezone.now()
    try:
        deleted_count, _ = ChatSession.objects.filter(
            is_favorite=False,
            delete_after__lte=now,
        ).delete()
    except Exception:
        logger.exception('Failed to delete old chat sessions')
        raise

    logger.info('Deleted %d expired chat sessions', deleted_count)
    return f'Удалено сессий: {deleted_count}'


@shared_task(name='cleanup.reset_daily_counters')
def reset_daily_counters():
    """
    Сбрасывает дневные счётчики запросов.
    Запускается каждый день в полночь.
    """
    from users.models import UsageCounter

    today = date.today()
    try:
        updated = UsageCounter.objects.exclude(
            last_reset_daily=today
        ).update(
            daily_count=0,
            last_reset_daily=today,
        )
    except Exception:
        logger.exception('Failed to reset daily counters')
        raise

    logger.info('Reset %d daily usage counters', updated)
    return f'Сброшено дневных счётчиков: {updated}'


@shared_task(name='cleanup.reset_monthly_counters')
def reset_monthly_counters():
    """
    Сбрасывает месячные счётчики.
    Запускается 1-го числа каждого месяца.
    """
    from users.models import UsageCounter

    today = date.today()
    first_day = today.replace(day=1)
    try:
        updated = UsageCounter.objects.exclude(
            last_reset_monthly=first_day
        ).update(
            monthly_count=0,
            last_reset_monthly=first_day,
        )
    except Exception:
        logger.exception('Failed to reset monthly counters')
        raise

    logger.info('Reset %d monthly usage counters', updated)
    return f'Сброшено месячных счётчиков: {updated}'
