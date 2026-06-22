"""
独立抠图微服务 (Background Removal Microservice)

使用 rembg + isnet-anime 模型对二次元/Gacha 立绘做前景分割，
正确保留人脸、发丝边缘，去除背景。

由 Java 后端 (AssetController) 通过 HTTP 调用：
    POST /remove-bg   请求体为原始图片字节，返回去背后的 PNG 字节
    GET  /health      健康检查

启动:
    uvicorn app:app --host 127.0.0.1 --port 8500
"""
import io
import os

from fastapi import FastAPI, Request, Response, HTTPException
from starlette.concurrency import run_in_threadpool
from rembg import remove, new_session

# 可用模型: isnet-anime(二次元立绘最佳) / u2net(通用) / u2netp(轻量) / isnet-general-use
MODEL_NAME = os.getenv("REMBG_MODEL", "isnet-anime")

# 是否对透明边缘做 alpha matting (更柔和的发丝边缘, 略慢)
ALPHA_MATTING = os.getenv("REMBG_ALPHA_MATTING", "false").lower() in ("1", "true", "yes")

app = FastAPI(title="AI RenPy Studio Matting Service", version="1.0.0")

# 进程启动时加载一次模型, 复用 session, 避免每次请求重复加载
_session = new_session(MODEL_NAME)


@app.get("/health")
def health():
    return {"status": "ok", "model": MODEL_NAME, "alpha_matting": ALPHA_MATTING}


@app.post("/remove-bg")
async def remove_bg(request: Request):
    data = await request.body()
    if not data:
        raise HTTPException(status_code=400, detail="请求体为空, 需要原始图片字节")

    # rembg.remove() 是 CPU 密集的同步调用, 放到线程池执行, 避免阻塞 uvicorn 事件循环
    return await run_in_threadpool(_remove_bg_sync, data)


def _remove_bg_sync(data: bytes) -> Response:
    try:
        if ALPHA_MATTING:
            output = remove(
                data,
                session=_session,
                alpha_matting=True,
                alpha_matting_foreground_threshold=240,
                alpha_matting_background_threshold=15,
                alpha_matting_erode_size=11,
            )
        else:
            output = remove(data, session=_session)
    except Exception as exc:  # noqa: BLE001
        raise HTTPException(status_code=500, detail=f"抠图失败: {exc}") from exc

    return Response(content=output, media_type="image/png")


if __name__ == "__main__":
    import uvicorn

    host = os.getenv("MATTING_HOST", "127.0.0.1")
    port = int(os.getenv("MATTING_PORT", "8500"))
    uvicorn.run(app, host=host, port=port)
