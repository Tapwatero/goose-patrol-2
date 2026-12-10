package com.goosepatrol.model;

import java.util.ArrayList;

import com.badlogic.gdx.Gdx;
import java.util.Arrays;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;

//ALWAYS check is sound system is null before calling music/sound effects. Tests will fail otherwise.
public class SoundSystem {
    public Music music_default;

    public Sound playerFootstep1;
    public Sound playerFootstep2;
    public Sound playerFootstep3;
    public Sound playerFootstep4;
    public Sound playerFootstep5;
    public Sound playerFootstep6;
    public Sound gooseHonk1;
    public Sound gooseFlap1;

    public ArrayList<Sound> playerFootstep;

    //currentlyPlaying will have a copy of whatever the most recently passed track to playMusic() was, allowing pausing and resuming.
    public Music currentlyPlaying;

    //Initialises all sounds before they can be called. Any sounds added must be included here and defined as a variable above.
    public void create() {
        music_default = Gdx.audio.newMusic(Gdx.files.internal("sound/music/default.ogg"));

        // Player sounds
        playerFootstep1 = Gdx.audio.newSound(Gdx.files.internal("sound/player_footstep_1.ogg"));
        playerFootstep2 = Gdx.audio.newSound(Gdx.files.internal("sound/player_footstep_2.ogg"));
        playerFootstep3 = Gdx.audio.newSound(Gdx.files.internal("sound/player_footstep_3.ogg"));
        playerFootstep4 = Gdx.audio.newSound(Gdx.files.internal("sound/player_footstep_4.ogg"));
        playerFootstep5 = Gdx.audio.newSound(Gdx.files.internal("sound/player_footstep_5.ogg"));
        playerFootstep6 = Gdx.audio.newSound(Gdx.files.internal("sound/player_footstep_6.ogg"));

        // Geese sounds
        gooseHonk1 = Gdx.audio.newSound(Gdx.files.internal("sound/goose_honk_1.ogg"));
        gooseFlap1 = Gdx.audio.newSound(Gdx.files.internal("sound/goose_flap_1.ogg"));

        // Initialise groups of sounds for randomisation
        playerFootstep = new ArrayList<Sound>(
            Arrays.asList(playerFootstep1, playerFootstep2, playerFootstep3, playerFootstep4, playerFootstep5, playerFootstep6)
        );
	}

    public void playSound(Sound sound, float volume) {
        sound.play(volume*GameConfig.SOUND_MODIFIER);
    }

    //Plays a random sound from the array passed to it.
    public void playSoundRandom(ArrayList<Sound> sounds, float volume) {
        int rand = (int) (Math.random() * sounds.size());
        Sound sound = sounds.get(rand);
        sound.play(volume*GameConfig.SOUND_MODIFIER);
    }

    //Volume will automatically be set to the default in GameConfig. As all music is standardised volume wise, per track tweaking is not needed.
    public void playMusic(Music music) {
        music.play();
        currentlyPlaying = music;
        music.setLooping(true);
        music.setVolume(GameConfig.MUSIC_VOLUME);
    }

    public void pauseMusic() {
        if (currentlyPlaying != null) {
            currentlyPlaying.pause();
        }
    }

    public void resumeMusic() {
        if (currentlyPlaying != null) {
            currentlyPlaying.play();
        }
    }

	public void dispose() {
        music_default.dispose();

        playerFootstep1.dispose();
        playerFootstep2.dispose();
        playerFootstep3.dispose();
        playerFootstep4.dispose();
        playerFootstep5.dispose();
        playerFootstep6.dispose();
        gooseHonk1.dispose();
        gooseFlap1.dispose();
	}
}
