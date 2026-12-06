package com.goosepatrol.model;

import java.util.ArrayList;

import com.badlogic.gdx.Gdx;
/*import java.util.Arrays;
import com.badlogic.gdx.Gdx;*/
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;

public class SoundSystem {
    public Music music_default;

    //currentlyPlaying will have a copy of whatever the most recently passed track to playMusic() was, allowing pausing and resuming.
    public Music currentlyPlaying;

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

    public void playMusic(Music music, float volume) {
        music.play();
        currentlyPlaying = music;
        music.setLooping(true);
        music.setVolume(volume);
    }

    public void pauseMusic() {
        currentlyPlaying.pause();
    }

    public void resumeMusic() {
        currentlyPlaying.play();
    }

	public void dispose() {
        music_default.dispose();
        currentlyPlaying.dispose();
	}
}
