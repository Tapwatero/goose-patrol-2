package com.goosepatrol.model;

import java.util.ArrayList;

import com.badlogic.gdx.Gdx;
/*import java.util.Arrays;*/
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;

public class SoundSystem {
    public Music music_default;

    //currentlyPlaying will have a copy of whatever the most recently passed track to playMusic() was, allowing pausing and resuming.
    public Music currentlyPlaying;

    //Initialises all sounds before they can be called. Any sounds added must be included here and defined as a variable above.
    public void create() {
        music_default = Gdx.audio.newMusic(Gdx.files.internal("sound/music/default.ogg"));
	}

    public void playSound(Sound sound, float volume) {
        sound.play(volume);
    }

    public void playSoundRandom(ArrayList<Sound> sounds, float volume) {
        int rand = (int) (Math.random() * sounds.size());
        Sound sound = sounds.get(rand);
        sound.play(volume);
    }

    //Volume will automatically be set to the default in GameConfig. As all music is standardised volume wise, per track tweaking is not needed.
    public void playMusic(Music music) {
        music.play();
        currentlyPlaying = music;
        music.setLooping(true);
        music.setVolume(GameConfig.MUSIC_VOLUME);
    }

    public void pauseMusic() {
        currentlyPlaying.pause();
    }

    public void resumeMusic() {
        currentlyPlaying.play();
    }

	public void dispose() {
        music_default.dispose();
        //currentlyPlaying must be disposed of separately, even though it is a copy.
        currentlyPlaying.dispose();
	}
}
