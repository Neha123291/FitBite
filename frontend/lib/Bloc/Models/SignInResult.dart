class SignInResult {
  String token;
  int expiresIn;
  int userId;

  SignInResult({
    required this.token,
    required this.expiresIn,
    required this.userId,
  });

  SignInResult.fromJson(Map<String, dynamic> json)
      : token = json['token'],
        expiresIn = json['expiresIn'],
        userId = json['userId'];

  @override
  String toString() {
    return 'SignInResult{token: $token, expiresIn: $expiresIn, userId: $userId}';
  }
}