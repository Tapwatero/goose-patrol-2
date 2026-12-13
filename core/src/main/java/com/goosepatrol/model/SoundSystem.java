package com.goosepatrol.model;

import java.util.ArrayList;

import com.badlogic.gdx.Gdx;
import java.util.Arrays;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;

//ALWAYS check if sound system is null before calling music/sound effects. Tests will fail otherwise.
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
    public Sound gooseHiss1;
    public Sound gooseHiss2;
    public Sound gooseHiss3;
    public Sound gooseHiss4;
    public Sound itemThrow1;
    public Sound itemAcquire1;
    public Sound itemAcquire2;
    public Sound breadHit1;
    public Sound coffeeDrink1;
    public Sound lanyardEquip1;
    public Sound signPlace1;
    public Sound appBeep1;
    public Sound appBeep2;
    public Sound appBeep3;
    public Sound spinachHit1;
    public Sound eggHit1;
    public Sound eggSlip1;

    public ArrayList<Sound> playerFootstep;
    public ArrayList<Sound> gooseHiss;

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
        gooseHiss1 = Gdx.audio.newSound(Gdx.files.internal("sound/goose_hiss_1.ogg"));
        gooseHiss2 = Gdx.audio.newSound(Gdx.files.internal("sound/goose_hiss_2.ogg"));
        gooseHiss3 = Gdx.audio.newSound(Gdx.files.internal("sound/goose_hiss_3.ogg"));
        gooseHiss4 = Gdx.audio.newSound(Gdx.files.internal("sound/goose_hiss_4.ogg"));

        // Shared item sounds
        itemThrow1 = Gdx.audio.newSound(Gdx.files.internal("sound/item_throw_1.ogg"));
        itemAcquire1 = Gdx.audio.newSound(Gdx.files.internal("sound/item_acquire_1.ogg"));
        itemAcquire2 = Gdx.audio.newSound(Gdx.files.internal("sound/item_acquire_2.ogg"));

        // Bread launcher sounds
        breadHit1 = Gdx.audio.newSound(Gdx.files.internal("sound/bread_hit_1.ogg"));

        // Coffee sounds
        coffeeDrink1 = Gdx.audio.newSound(Gdx.files.internal("sound/coffee_drink_1.ogg"));

        // Lanyard sounds
        lanyardEquip1 = Gdx.audio.newSound(Gdx.files.internal("sound/lanyard_equip_1.ogg"));

        // Wet floor sign sounds
        signPlace1 = Gdx.audio.newSound(Gdx.files.internal("sound/sign_place_1.ogg"));

        // Campus safety app sounds
        appBeep1 = Gdx.audio.newSound(Gdx.files.internal("sound/app_beep_1.ogg"));
        appBeep2 = Gdx.audio.newSound(Gdx.files.internal("sound/app_beep_2.ogg"));
        appBeep3 = Gdx.audio.newSound(Gdx.files.internal("sound/app_beep_3.ogg"));

        // Spinach sounds
        spinachHit1 = Gdx.audio.newSound(Gdx.files.internal("sound/spinach_hit_1.ogg"));

        // Egg launcher sounds
        eggHit1 = Gdx.audio.newSound(Gdx.files.internal("sound/egg_hit_1.ogg"));
        eggSlip1 = Gdx.audio.newSound(Gdx.files.internal("sound/egg_slip_1.ogg"));

        // Initialise groups of sounds for randomisation
        playerFootstep = new ArrayList<Sound>(
            Arrays.asList(playerFootstep1, playerFootstep2, playerFootstep3, playerFootstep4, playerFootstep5, playerFootstep6)
        );
        gooseHiss = new ArrayList<Sound>(
            Arrays.asList(gooseHiss1, gooseHiss2, gooseHiss3, gooseHiss4)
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
        gooseHiss1.dispose();
        gooseHiss2.dispose();
        gooseHiss3.dispose();
        gooseHiss4.dispose();
        itemThrow1.dispose();
        itemAcquire1.dispose();
        itemAcquire2.dispose();
        breadHit1.dispose();
        coffeeDrink1.dispose();
        lanyardEquip1.dispose();
        signPlace1.dispose();
        appBeep1.dispose();
        appBeep2.dispose();
        appBeep3.dispose();
        spinachHit1.dispose();
        eggHit1.dispose();
        eggSlip1.dispose();
	}
}
