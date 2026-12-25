import 'package:flutter/widgets.dart';

import 'src/host.dart';
import 'src/page.dart';

void main() {
  WidgetsFlutterBinding.ensureInitialized();
  runApp(CollectionApp(host: ChannelHost()));
}
