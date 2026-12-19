Feature: User registration, RS256 JWT authentication, and JWKS exposure

  Scenario: Register a new user successfully
    When a user registers with name "Maria Souza", email "maria.bdd@fiap.com.br", and password "Password123"
    Then the response status should be 201
    And the response email should be "maria.bdd@fiap.com.br"

  Scenario: Reject duplicate email registration
    Given a registered user with name "Joao Lima", email "joao.dup@fiap.com.br", and password "Password123"
    When a user registers with name "Joao Outro", email "joao.dup@fiap.com.br", and password "Password123"
    Then the response status should be 409

  Scenario: Authenticate registered user and retrieve profile with JWT
    Given a registered user with name "Paula Costa", email "paula.login@fiap.com.br", and password "Password123"
    When the user logs in with email "paula.login@fiap.com.br" and password "Password123"
    Then the response status should be 200
    And a valid RS256 JWT access token should be returned
    When the user requests their profile with the access token
    Then the response status should be 200
    And the response email should be "paula.login@fiap.com.br"

  Scenario: Reject login with wrong password
    Given a registered user with name "Lucas Alves", email "lucas.fail@fiap.com.br", and password "Password123"
    When the user logs in with email "lucas.fail@fiap.com.br" and password "WrongPassword1"
    Then the response status should be 401

  Scenario: Expose JWKS public key for downstream verification
    When a client requests the JWKS endpoint
    Then the response status should be 200
    And the JWKS response should contain an RSA signing key
