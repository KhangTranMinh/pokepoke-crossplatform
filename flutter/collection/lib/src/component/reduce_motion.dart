import 'package:flutter/widgets.dart';

bool reduceMotion(BuildContext context) =>
    MediaQuery.disableAnimationsOf(context) || MediaQuery.reduceMotionOf(context);
