package com.beautysaloon.app.userinterface.web.admin;

import com.beautysaloon.app.domain.ai.AiAccountNotFoundException;
import com.beautysaloon.app.domain.ai.DuplicateAiAccountNameException;
import com.beautysaloon.app.domain.user.AccountAccessDeniedException;
import com.beautysaloon.app.domain.user.AdminSelfModificationException;
import com.beautysaloon.app.domain.user.DuplicateEmailException;
import com.beautysaloon.app.domain.user.UserNotFoundException;
import com.beautysaloon.app.userinterface.web.account.OwnAccountController;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(
    assignableTypes = {
      AdminUserController.class,
      AdminAiAccountController.class,
      OwnAccountController.class
    })
public class ApiExceptionHandler {

  @ExceptionHandler({UserNotFoundException.class, AiAccountNotFoundException.class})
  public ResponseEntity<String> handleNotFound(RuntimeException exception) {
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(exception.getMessage());
  }

  @ExceptionHandler(AccountAccessDeniedException.class)
  public ResponseEntity<String> handleForbidden(AccountAccessDeniedException exception) {
    return ResponseEntity.status(HttpStatus.FORBIDDEN).body(exception.getMessage());
  }

  @ExceptionHandler({DuplicateEmailException.class, DuplicateAiAccountNameException.class})
  public ResponseEntity<String> handleDuplicate(RuntimeException exception) {
    return ResponseEntity.status(HttpStatus.CONFLICT).body(exception.getMessage());
  }

  @ExceptionHandler({AdminSelfModificationException.class, IllegalArgumentException.class})
  public ResponseEntity<String> handleBadRequest(RuntimeException exception) {
    return ResponseEntity.badRequest().body(exception.getMessage());
  }
}
