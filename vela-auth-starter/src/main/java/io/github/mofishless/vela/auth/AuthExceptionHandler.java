package io.github.mofishless.vela.auth;

import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.exception.NotPermissionException;
import cn.dev33.satoken.exception.NotRoleException;
import io.github.mofishless.vela.core.result.R;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 认证与鉴权异常处理器，将 Sa-Token 异常统一映射为 HTTP 401/403 响应。
 */
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE + 100)
public class AuthExceptionHandler {

    /**
     * 处理未登录、Token 无效或登录已过期异常。
     *
     * @param exception 未登录异常
     * @return HTTP 401 及统一失败响应
     */
    @ExceptionHandler(NotLoginException.class)
    public ResponseEntity<R<Void>> handleNotLogin(NotLoginException exception) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(R.fail("未登录或登录已过期"));
    }

    /**
     * 处理缺少权限标识或缺少角色异常。
     *
     * @param exception 鉴权拒绝异常
     * @return HTTP 403 及统一失败响应
     */
    @ExceptionHandler({NotPermissionException.class, NotRoleException.class})
    public ResponseEntity<R<Void>> handleNoPermission(Exception exception) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(R.fail("无权限访问"));
    }
}
