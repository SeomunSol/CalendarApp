from datetime import datetime
import uuid

def generate_uuid_with_timestamp():
    uid = str(uuid.uuid4())
    timestamp = datetime.utcnow().strftime("%Y%m%d%H%M%S%f")
    return f"{uid}_{timestamp}"

def created_at_from_id(doc_id: str) -> str:
    # generate_uuid_with_timestamp()가 ID 끝에 붙인 생성 시각(정렬용)
    return doc_id.rsplit("_", 1)[-1]
