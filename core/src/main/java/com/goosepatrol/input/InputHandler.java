package com.goosepatrol.input;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.goosepatrol.model.GameSession;
import com.goosepatrol.model.Items;
import com.goosepatrol.model.RunState;

import java.util.function.IntPredicate;

/**
 * Turns keys into commands on the run. libGDX calls keyDown before the frame's update, so a
 * pause takes effect in the same frame (FR_PAUSE).
 */
public class InputHandler extends InputAdapter {

  /** Starts the run (FR_PAUSE). */
  public static final int START_KEY = Input.Keys.SPACE;

  /** Also starts the run */
  public static final int ENTER_KEY = Input.Keys.ENTER;

  /** Pauses and resumes the run (FR_PAUSE). */
  public static final int PAUSE_KEY = Input.Keys.P;

  /** Brings up a help screen. Pauses the game if it is not already paused */
  public static final int HELP_KEY = Input.Keys.H;

  /** Brings up the list of achievements. Pauses the game if it is not already paused */
  public static final int ACHIEVEMENT_KEY = Input.Keys.C;

  /** If RunState is PLAYING, pauses. If it is paused or in the achievements or help screen, returns to the PLAYING state */
  public static final int ESCAPE_KEY = Input.Keys.ESCAPE;

  /** Moves the student up (FR_MOVE). */
  public static final int UP_KEY = Input.Keys.W;

  /** Moves the student down (FR_MOVE). */
  public static final int DOWN_KEY = Input.Keys.S;

  /** Moves the student left (FR_MOVE). */
  public static final int LEFT_KEY = Input.Keys.A;

  /** Moves the student right (FR_MOVE). */
  public static final int RIGHT_KEY = Input.Keys.D;

  /** Moves the student up, as {@link #UP_KEY} does (FR_MOVE). */
  public static final int UP_ARROW = Input.Keys.UP;

  /** Moves the student down, as {@link #DOWN_KEY} does (FR_MOVE). */
  public static final int DOWN_ARROW = Input.Keys.DOWN;

  /** Moves the student left, as {@link #LEFT_KEY} does (FR_MOVE). */
  public static final int LEFT_ARROW = Input.Keys.LEFT;

  /** Moves the student right, as {@link #RIGHT_KEY} does (FR_MOVE). */
  public static final int RIGHT_ARROW = Input.Keys.RIGHT;

  // Item keys
  public static final int COFFEE_KEY = Input.Keys.NUM_1;
  public static final int BREAD_KEY = Input.Keys.NUM_2;
  public static final int SAFETYAPP_KEY= Input.Keys.NUM_4;
  public static final int LANYARD_KEY = Input.Keys.NUM_6;
  public static final int WETFLOORSIGN_KEY = Input.Keys.NUM_7;
  public static final int SPINACH_KEY = Input.Keys.NUM_3;
  public static final int EGG_LAUNCHER_KEY = Input.Keys.NUM_5;

  // Alphabet keys for name selection
  public static final int A = Input.Keys.A;
  public static final int B = Input.Keys.B;
  public static final int C = Input.Keys.C;
  public static final int D = Input.Keys.D;
  public static final int E = Input.Keys.E;
  public static final int F = Input.Keys.F;
  public static final int G = Input.Keys.G;
  public static final int H = Input.Keys.H;
  public static final int I = Input.Keys.I;
  public static final int J = Input.Keys.J;
  public static final int K = Input.Keys.K;
  public static final int L = Input.Keys.L;
  public static final int M = Input.Keys.M;
  public static final int N = Input.Keys.N;
  public static final int O = Input.Keys.O;
  public static final int P = Input.Keys.P;
  public static final int Q = Input.Keys.Q;
  public static final int R = Input.Keys.R;
  public static final int S = Input.Keys.S;
  public static final int T = Input.Keys.T;
  public static final int U = Input.Keys.U;
  public static final int V = Input.Keys.V;
  public static final int W = Input.Keys.W;
  public static final int X = Input.Keys.X;
  public static final int Y = Input.Keys.Y;
  public static final int Z = Input.Keys.Z;
  public static final int BACK = Input.Keys.BACKSPACE;

  private final GameSession session;
  private final IntPredicate isHeld;

  /**
   * Makes the key handler for one run.
   *
   */
  public InputHandler(GameSession session, IntPredicate isHeld) {
    this.session = session;
    this.isHeld = isHeld;
  }

  /**
   * Handles one key press.
   *
   */
  @Override
  public boolean keyDown(int keycode) {
    if (session.getState() == RunState.READY) {
      if ((keycode == START_KEY || keycode == ENTER_KEY) && session.getName() != "") {
        session.start();
        return true;
      }
      if (keycode == A) {
        session.addNameLetter('A');
        return true;
      } else if (keycode == B) {
        session.addNameLetter('B');
        return true;
      } else if (keycode == C) {
        session.addNameLetter('C');
        return true;
      } else if (keycode == D) {
        session.addNameLetter('D');
        return true;
      } else if (keycode == E) {
        session.addNameLetter('E');
        return true;
      } else if (keycode == F) {
        session.addNameLetter('F');
        return true;
      } else if (keycode == G) {
        session.addNameLetter('G');
        return true;
      } else if (keycode == H) {
        session.addNameLetter('H');
        return true;
      } else if (keycode == I) {
        session.addNameLetter('I');
        return true;
      } else if (keycode == J) {
        session.addNameLetter('J');
        return true;
      } else if (keycode == K) {
        session.addNameLetter('K');
        return true;
      } else if (keycode == L) {
        session.addNameLetter('L');
        return true;
      } else if (keycode == M) {
        session.addNameLetter('M');
        return true;
      } else if (keycode == N) {
        session.addNameLetter('N');
        return true;
      } else if (keycode == O) {
        session.addNameLetter('O');
        return true;
      } else if (keycode == P) {
        session.addNameLetter('P');
        return true;
      } else if (keycode == Q) {
        session.addNameLetter('Q');
        return true;
      } else if (keycode == R) {
        session.addNameLetter('R');
        return true;
      } else if (keycode == S) {
        session.addNameLetter('S');
        return true;
      } else if (keycode == T) {
        session.addNameLetter('T');
        return true;
      } else if (keycode == U) {
        session.addNameLetter('U');
        return true;
      } else if (keycode == V) {
        session.addNameLetter('V');
        return true;
      } else if (keycode == W) {
        session.addNameLetter('W');
        return true;
      } else if (keycode == X) {
        session.addNameLetter('X');
        return true;
      } else if (keycode == Y) {
        session.addNameLetter('Y');
        return true;
      } else if (keycode == Z) {
        session.addNameLetter('Z');
        return true;
      } else if (keycode == BACK) {
        session.removeNameLetter();
        return true;
      }
    }

    if (keycode == ESCAPE_KEY) {
      session.escape();
      return true;
    }

    if (keycode == PAUSE_KEY) {
      session.togglePause();
      return true;
    }

    if (keycode == HELP_KEY) {
      session.toggleHelp();
      return true;
    }

    if (keycode == ACHIEVEMENT_KEY) {
      session.toggleAchievements();
      return true;
    }

    if (session.getState() == RunState.HELP || session.getState() == RunState.ACHIEVEMENTS) {
      if (keycode == RIGHT_ARROW) {
        session.traverseRight();
        return true;
      }
      if (keycode == LEFT_ARROW) {
        session.traverseLeft();
        return true;
      }
    }

    if (session.getState() == RunState.PLAYING) {
      //if (session.itemsEnabled){
        if (keycode == COFFEE_KEY) {
          session.useItem(Items.COFFEE);
          return true;
        } else if (keycode == BREAD_KEY) {
          session.useItem(Items.BREAD);
          return true;
        } else if (keycode == LANYARD_KEY) {
          session.useItem(Items.LANYARD);
          return true;
        } else if (keycode == WETFLOORSIGN_KEY) {
          session.useItem(Items.WETFLOORSIGN);
          return true;
        } else if (keycode == SAFETYAPP_KEY) {
          session.useItem(Items.SAFETYAPP);
          return true;
        } else if (keycode == SPINACH_KEY) {
          session.useItem(Items.SPINACH);
          return true;
        } else if (keycode == EGG_LAUNCHER_KEY) {
          session.useItem(Items.EGGLAUNCHER);
          return true;
        }
    //}

      if (keycode==Input.Keys.NUMPAD_0) {
        session.getSafetyApp().codeInput(0,session);
        return true;
      } else if (keycode==Input.Keys.NUMPAD_1) {
        session.getSafetyApp().codeInput(1,session);
        return true;
      } else if (keycode==Input.Keys.NUMPAD_2) {
        session.getSafetyApp().codeInput(2,session);
        return true;
      } else if (keycode==Input.Keys.NUMPAD_3) {
        session.getSafetyApp().codeInput(3,session);
        return true;
      } else if(keycode==Input.Keys.NUMPAD_4) {
        session.getSafetyApp().codeInput(4,session);
        return true;
      } else if(keycode==Input.Keys.NUMPAD_5) {
        session.getSafetyApp().codeInput(5,session);
        return true;
      } else if(keycode==Input.Keys.NUMPAD_6) {
        session.getSafetyApp().codeInput(6,session);
        return true;
      } else if(keycode==Input.Keys.NUMPAD_7) {
        session.getSafetyApp().codeInput(7,session);
        return true;
      } else if(keycode==Input.Keys.NUMPAD_8) {
        session.getSafetyApp().codeInput(8,session);
        return true;
      } else if(keycode==Input.Keys.NUMPAD_9) {
        session.getSafetyApp().codeInput(9,session);
        return true;
      } 
    } 
      return false;
  }

  

  /**
   * Reads the held movement keys and passes the direction to the run (FR_MOVE). Call it once per frame, before GameSession.update.
   *  Each of x and y is -1, 0 or 1 opposite keys cancel, so holding left and
   * right gives x = 0.
   */
  public void readMovement() {
    int x = axis(LEFT_KEY, LEFT_ARROW, RIGHT_KEY, RIGHT_ARROW);
    int y = axis(DOWN_KEY, DOWN_ARROW, UP_KEY, UP_ARROW);
    session.setMoveInput(x, y);
  }

  /** Returns -1 if a negative key is held, 1 if a positive one is, and 0 for both or neither. */
  private int axis(int negative, int negativeArrow, int positive, int positiveArrow) {
    int value = 0;
    if (isHeld.test(negative) || isHeld.test(negativeArrow)) {
      value--;
    }
    if (isHeld.test(positive) || isHeld.test(positiveArrow)) {
      value++;
    }
    return value;
  }
}
