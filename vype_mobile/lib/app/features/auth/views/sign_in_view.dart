import 'package:flutter/material.dart';
import 'package:get/get.dart';

import '../../../core/theme/vype_theme.dart';
import '../../../widgets/vype_widgets.dart';
import '../controllers/auth_controller.dart';

class SignInView extends GetView<AuthController> {
  SignInView({super.key});
  final identifier = TextEditingController();
  final password = TextEditingController();

  @override
  Widget build(BuildContext context) => Scaffold(
    body: SafeArea(
      child: Padding(
        padding: const EdgeInsets.symmetric(horizontal: 24),
        child: Obx(
          () => Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              const SizedBox(height: 23),
              Text(
                'Sign in',
                style: Theme.of(context).textTheme.headlineMedium,
              ),
              const SizedBox(height: 100),
              const Center(
                child: Text(
                  'vype.',
                  style: TextStyle(
                    fontSize: 64,
                    fontWeight: FontWeight.w700,
                    color: VypeColors.purple,
                  ),
                ),
              ),
              const SizedBox(height: 2),
              Center(
                child: Text(
                  'Connect with your world.',
                  style: Theme.of(context).textTheme.bodyMedium
                      ?.copyWith(color: VypeColors.muted),
                ),
              ),
              const SizedBox(height: 46),
              VypeField(controller: identifier, hint: 'Username'),
              const SizedBox(height: 13),
              VypeField(controller: password, hint: 'Password', password: true),
              const SizedBox(height: 23),
              VypeButton(
                label: 'Log in',
                busy: controller.loading.value,
                onPressed: () =>
                    controller.login(identifier.text.trim(), password.text),
              ),
              if (controller.error.isNotEmpty)
                Padding(
                  padding: const EdgeInsets.only(top: 12),
                  child: Text(
                    controller.error.value,
                    style: const TextStyle(color: Colors.red),
                  ),
                ),
              const SizedBox(height: 16),
              const Center(
                child: Text(
                  'Forgot password?',
                  style: TextStyle(color: VypeColors.purple),
                ),
              ),
              const Spacer(),
              const Center(
                child: Text(
                  'Create an account',
                  style: TextStyle(
                    color: VypeColors.purple,
                    fontWeight: FontWeight.w700,
                  ),
                ),
              ),
              const SizedBox(height: 44),
            ],
          ),
        ),
      ),
    ),
  );
}
