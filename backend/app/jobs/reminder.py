# app/jobs/reminder.py
from app.core.database import messaging
from app.services import todo_service, user_service

def send_due_soon_notifications():
    users = user_service.get_all_users_with_tokens()
    for user in users:
        # 한 사용자의 오류(만료된 토큰 등)가 나머지 사용자의 알림을 막지 않도록 사용자별로 처리한다.
        try:
            todos = todo_service.get_unchecked_todos_due_today(user["id"])
            if todos:
                message = messaging.Message(
                    token=user["fcm_token"],
                    notification=messaging.Notification(
                        title="아직 안 끝낸 일이 있어요!",
                        body=f"오늘 마감인데 아직 완료 안 된 할일이 {len(todos)}개 있어요!",
                    ),
                )
                response = messaging.send(message)
                print(f"✅ Sent to {user['id']} - {response}")
        except Exception as e:
            print(f"❌ Failed to send to {user['id']} - {e}")
