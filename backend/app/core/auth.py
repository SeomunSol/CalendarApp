import os
import secrets
from typing import Optional
from fastapi import Request, Header
from datetime import datetime, timedelta
from jose import jwt, JWTError
from fastapi import HTTPException
from dotenv import load_dotenv

BASE_DIR = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
load_dotenv(os.path.join(BASE_DIR, ".env"))
SECRET_KEY = os.getenv("SECRET_KEY")
ALGORITHM = "HS256"
ACCESS_TOKEN_EXPIRE_MINUTES = 86400
PUSH_API_KEY = os.getenv("PUSH_API_KEY")

def create_access_token(data: dict, expires_delta: timedelta = None):
    to_encode = data.copy()
    expire = datetime.utcnow() + (expires_delta or timedelta(minutes=15))
    to_encode.update({"exp": expire})
    encoded_jwt = jwt.encode(to_encode, SECRET_KEY, algorithm=ALGORITHM)
    return encoded_jwt

def get_current_user(request: Request) -> str:
    auth_header = request.headers.get("authorization")

    if not auth_header or not auth_header.startswith("Bearer "):
        raise HTTPException(status_code=401, detail="Authorization header missing or invalid")

    token = auth_header.split(" ")[1]
    
    try:
        payload = jwt.decode(token, SECRET_KEY, algorithms=[ALGORITHM])
        user_id = payload.get("sub")
        if not user_id:
            raise HTTPException(status_code=401, detail="Token missing subject (sub)")
        return user_id
    except JWTError:
        raise HTTPException(status_code=401, detail="Invalid token")

# 푸시 API는 사용자가 아니라 서버 관리자·스케줄러가 호출하므로 서버 전용 키로 확인한다.
def verify_push_key(x_push_key: Optional[str] = Header(None)):
    # 키가 설정되지 않은 서버에서는 모든 요청을 거절한다.
    if not PUSH_API_KEY or not x_push_key or not secrets.compare_digest(
        x_push_key.encode(), PUSH_API_KEY.encode()
    ):
        raise HTTPException(status_code=401, detail="Invalid push key")
