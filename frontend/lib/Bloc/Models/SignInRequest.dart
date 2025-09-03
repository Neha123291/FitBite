class SignInRequest {
  String email;
  String password;

  SignInRequest({required this.email, required this.password});

  SignInRequest.fromJson(Map<String, dynamic> res)
      : email = res['email']?? '',
        password = res['password']?? '';

  Map<String, dynamic> toJson() => {
    'email': email,
    'password': password,
  };

  @override
  String toString() {
    return 'SignInRequest{email: $email, password: $password}'; // Updated to use email
  }
}