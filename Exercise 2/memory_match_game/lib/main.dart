import 'dart:async';
import 'dart:math';

import 'package:flutter/material.dart';
import 'package:flutter/services.dart';

void main() {
  runApp(const MemoryGameApp());
}

class MemoryGameApp extends StatelessWidget {
  const MemoryGameApp({super.key});

  @override
  Widget build(BuildContext context) {
    return const MaterialApp(
      debugShowCheckedModeBanner: false,
      home: MemoryGameScreen(),
    );
  }
}

class MemoryGameScreen extends StatefulWidget {
  const MemoryGameScreen({super.key});

  @override
  State<MemoryGameScreen> createState() =>
      _MemoryGameScreenState();
}

class _MemoryGameScreenState
    extends State<MemoryGameScreen> {

  final List<String> items = [
    '🐶',
    '🐱',
    '🐰',
    '🦄',
    '🦓',
    '💖',
    '⭐',
    '🍃',
    '🌸',
    '🦋',
  ];

  List<String> cards = [];

  List<bool> flipped = [];
  List<bool> matched = [];
  List<bool> hintVisible = [];

  int? firstIndex;
  int? secondIndex;

  bool waiting = false;

  int moves = 0;
  int hints = 3;

  bool soundOn = true;

  Timer? timer;
  int seconds = 0;

  @override
  void initState() {
    super.initState();
    startGame();
  }

  void startGame() {

    cards = [...items, ...items];

    cards.shuffle(Random());

    flipped =
        List.generate(cards.length, (_) => false);

    matched =
        List.generate(cards.length, (_) => false);

    hintVisible =
        List.generate(cards.length, (_) => false);

    firstIndex = null;
    secondIndex = null;

    waiting = false;

    moves = 0;
    hints = 3;
    seconds = 0;

    timer?.cancel();

    timer = Timer.periodic(
      const Duration(seconds: 1),
      (_) {

        if (mounted) {

          setState(() {
            seconds++;
          });
        }
      },
    );

    setState(() {});
  }

  String formattedTime() {

    int mins = seconds ~/ 60;
    int secs = seconds % 60;

    return '${mins.toString().padLeft(2, '0')}:${secs.toString().padLeft(2, '0')}';
  }

  void playTapSound() {

    if (!soundOn) return;

    SystemSound.play(SystemSoundType.click);
  }

  void flipCard(int index) {

    if (waiting) return;

    if (flipped[index] || matched[index]) {
      return;
    }

    playTapSound();

    setState(() {
      flipped[index] = true;
    });

    if (firstIndex == null) {

      firstIndex = index;

    } else {

      secondIndex = index;

      moves++;

      waiting = true;

      if (cards[firstIndex!] ==
          cards[secondIndex!]) {

        Future.delayed(
          const Duration(milliseconds: 500),
          () {

            if (!mounted) return;

            setState(() {

              matched[firstIndex!] = true;
              matched[secondIndex!] = true;
            });

            resetTurn();

            if (matched.every((m) => m)) {

              timer?.cancel();

              showWinDialog();
            }
          },
        );

      } else {

        Future.delayed(
          const Duration(milliseconds: 900),
          () {

            if (!mounted) return;

            setState(() {

              flipped[firstIndex!] = false;
              flipped[secondIndex!] = false;
            });

            resetTurn();
          },
        );
      }
    }
  }

  void resetTurn() {

    firstIndex = null;
    secondIndex = null;

    waiting = false;
  }

  void useHint() {

    if (hints <= 0) return;

    for (int i = 0; i < cards.length; i++) {

      for (int j = i + 1;
          j < cards.length;
          j++) {

        bool same =
            cards[i] == cards[j];

        bool available =
            !matched[i] &&
            !matched[j] &&
            !flipped[i] &&
            !flipped[j];

        if (same && available) {

          playTapSound();

          setState(() {

            hintVisible[i] = true;
            hintVisible[j] = true;

            hints--;
          });

          Future.delayed(
            const Duration(seconds: 1),
            () {

              if (!mounted) return;

              setState(() {

                hintVisible[i] = false;
                hintVisible[j] = false;
              });
            },
          );

          return;
        }
      }
    }
  }

  void toggleSound() {

    setState(() {
      soundOn = !soundOn;
    });

    ScaffoldMessenger.of(context).showSnackBar(

      SnackBar(

        duration:
            const Duration(milliseconds: 800),

        backgroundColor:
            const Color(0xFFB7CC63),

        content: Text(

          soundOn
              ? '🔊 Sound ON'
              : '🔇 Sound OFF',

          style: const TextStyle(
            color: Colors.white,
            fontWeight: FontWeight.bold,
          ),
        ),
      ),
    );
  }

  void showWinDialog() {

    showDialog(
      context: context,

      builder: (context) {

        return AlertDialog(

          shape: RoundedRectangleBorder(
            borderRadius:
                BorderRadius.circular(22),
          ),

          title: const Text(
            '🎉 You Won!',
            textAlign: TextAlign.center,
          ),

          content: Text(
            'Moves: $moves\nTime: ${formattedTime()}',
            textAlign: TextAlign.center,
          ),

          actions: [

            Center(
              child: ElevatedButton(

                style: ElevatedButton.styleFrom(
                  backgroundColor:
                      const Color(0xFFB7CC63),

                  foregroundColor:
                      Colors.white,
                ),

                onPressed: () {

                  Navigator.pop(context);

                  startGame();
                },

                child:
                    const Text('Play Again'),
              ),
            ),
          ],
        );
      },
    );
  }

  @override
  void dispose() {

    timer?.cancel();

    super.dispose();
  }

  @override
  Widget build(BuildContext context) {

    int matchedPairs =
        matched.where((m) => m).length ~/ 2;

    return Scaffold(

      backgroundColor:
          const Color(0xFFFFF6EA),

      appBar: AppBar(

        backgroundColor:
            const Color(0xFFFFDDBB),

        elevation: 0,

        centerTitle: true,

        title: const Text(
          'Memory Match',

          style: TextStyle(
            color: Color(0xFF5D4037),
            fontWeight: FontWeight.bold,
            fontSize: 26,
          ),
        ),
      ),

      body: SafeArea(

        child: Column(
          children: [

            const SizedBox(height: 10),

            Container(

              margin:
                  const EdgeInsets.symmetric(
                horizontal: 12,
              ),

              padding:
                  const EdgeInsets.symmetric(
                vertical: 14,
              ),

              decoration: BoxDecoration(

                color: Colors.white,

                borderRadius:
                    BorderRadius.circular(24),

                boxShadow: [

                  BoxShadow(
                    color:
                        Colors.brown.withValues(alpha: 0.08),

                    blurRadius: 8,
                  ),
                ],
              ),

              child: Row(

                mainAxisAlignment:
                    MainAxisAlignment.spaceEvenly,

                children: [

                  statBox(
                    Icons.timer,
                    'Time',
                    formattedTime(),
                    Colors.pink,
                  ),

                  statBox(
                    Icons.touch_app,
                    'Moves',
                    '$moves',
                    Colors.blue,
                  ),

                  statBox(
                    Icons.star,
                    'Pairs',
                    '$matchedPairs/10',
                    Colors.orange,
                  ),
                ],
              ),
            ),

            const SizedBox(height: 10),

            Container(

              padding:
                  const EdgeInsets.symmetric(
                horizontal: 18,
                vertical: 8,
              ),

              decoration: BoxDecoration(
                color:
                    const Color(0xFFFFE7E7),

                borderRadius:
                    BorderRadius.circular(16),
              ),

              child: const Text(

                '💖 Find all matching pairs! 💖',

                style: TextStyle(
                  fontSize: 15,
                  fontWeight: FontWeight.bold,
                  color: Color(0xFF6D4C41),
                ),
              ),
            ),

            const SizedBox(height: 10),

            Expanded(

              child: Padding(

                padding:
                    const EdgeInsets.symmetric(
                  horizontal: 10,
                ),

                child: GridView.builder(

                  physics:
                      const NeverScrollableScrollPhysics(),

                  itemCount: cards.length,

                  gridDelegate:
                      const SliverGridDelegateWithFixedCrossAxisCount(

                    crossAxisCount: 4,

                    crossAxisSpacing: 8,

                    mainAxisSpacing: 8,

                    childAspectRatio: 1.15,
                  ),

                  itemBuilder:
                      (context, index) {

                    bool visible =
                        flipped[index] ||
                        matched[index] ||
                        hintVisible[index];

                    return GestureDetector(

                      onTap: () =>
                          flipCard(index),

                      child:
                          AnimatedContainer(

                        duration:
                            const Duration(
                          milliseconds: 250,
                        ),

                        decoration:
                            BoxDecoration(

                          gradient: visible

                              ? const LinearGradient(
                                  colors: [
                                    Color(0xFFFFFFFF),
                                    Color(0xFFFFF1DD),
                                  ],
                                )

                              : const LinearGradient(
                                  colors: [
                                    Color(0xFFFFE1B6),
                                    Color(0xFFFFD4A3),
                                  ],
                                ),

                          borderRadius:
                              BorderRadius.circular(22),

                          border:
                              Border.all(
                            color:
                                const Color(0xFFFFC48C),
                            width: 1.5,
                          ),

                          boxShadow: [

                            BoxShadow(
                              color:
                                  Colors.brown.withValues(alpha: 0.10),

                              blurRadius: 5,

                              offset:
                                  const Offset(2, 4),
                            ),
                          ],
                        ),

                        child: Center(

                          child: Text(

                            visible
                                ? cards[index]
                                : '🐾',

                            style:
                                TextStyle(

                              fontSize:
                                  visible ? 32 : 22,
                            ),
                          ),
                        ),
                      ),
                    );
                  },
                ),
              ),
            ),

            Padding(

              padding:
                  const EdgeInsets.only(
                bottom: 14,
                top: 6,
              ),

              child: Row(

                mainAxisAlignment:
                    MainAxisAlignment.spaceEvenly,

                children: [

                  Container(

                    decoration: BoxDecoration(
                      color:
                          const Color(0xFFFFCFCF),

                      borderRadius:
                          BorderRadius.circular(22),
                    ),

                    child: IconButton(

                      onPressed:
                          toggleSound,

                      icon: Icon(
                        soundOn
                            ? Icons.volume_up
                            : Icons.volume_off,

                        color: Colors.redAccent,
                        size: 28,
                      ),
                    ),
                  ),

                  ElevatedButton.icon(

                    onPressed:
                        startGame,

                    style:
                        ElevatedButton.styleFrom(

                      backgroundColor:
                          const Color(0xFFB7CC63),

                      foregroundColor:
                          Colors.white,

                      padding:
                          const EdgeInsets.symmetric(
                        horizontal: 28,
                        vertical: 14,
                      ),

                      shape:
                          RoundedRectangleBorder(
                        borderRadius:
                            BorderRadius.circular(22),
                      ),
                    ),

                    icon: const Icon(
                      Icons.pets,
                    ),

                    label: const Text(

                      'New Game',

                      style: TextStyle(
                        fontSize: 18,
                        fontWeight: FontWeight.bold,
                      ),
                    ),
                  ),

                  Stack(

                    children: [

                      Container(

                        decoration: BoxDecoration(
                          color:
                              const Color(0xFFFFE08A),

                          borderRadius:
                              BorderRadius.circular(22),
                        ),

                        child:
                            IconButton(

                          onPressed:
                              useHint,

                          icon:
                              const Icon(
                            Icons.lightbulb,

                            color: Colors.orange,
                            size: 28,
                          ),
                        ),
                      ),

                      Positioned(

                        right: 0,
                        top: 0,

                        child: Container(

                          padding:
                              const EdgeInsets.all(5),

                          decoration:
                              const BoxDecoration(
                            color: Colors.red,
                            shape: BoxShape.circle,
                          ),

                          child: Text(

                            '$hints',

                            style: const TextStyle(
                              color: Colors.white,
                              fontSize: 10,
                              fontWeight: FontWeight.bold,
                            ),
                          ),
                        ),
                      ),
                    ],
                  ),
                ],
              ),
            ),
          ],
        ),
      ),
    );
  }

  Widget statBox(
    IconData icon,
    String title,
    String value,
    Color color,
  ) {

    return Column(

      children: [

        Icon(
          icon,
          size: 26,
          color: color,
        ),

        const SizedBox(height: 4),

        Text(

          title,

          style: const TextStyle(
            fontSize: 14,
            color: Color(0xFF5D4037),
            fontWeight: FontWeight.bold,
          ),
        ),

        const SizedBox(height: 2),

        Text(

          value,

          style: TextStyle(
            fontSize: 16,
            fontWeight: FontWeight.bold,
            color: color,
          ),
        ),
      ],
    );
  }
}