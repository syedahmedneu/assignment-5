/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.assignment5;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.sql.Time;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineEvent;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;

/**
 *
 * @author syedahmed
 */
public class Assignment5 {
    
     private static final Object lock = new Object();
    private static boolean isThread1Turn = true;
    private static final CountDownLatch finalNoteLatch = new CountDownLatch(2);

    private static final String FOLDER_PATH = "/Users/syedahmed/Documents/projects/info_5100/Assignment5/Sounds/";
    // Adjust this value (in milliseconds) to speed up or slow down the song
    private static final int NOTE_DELAY_MS = 750; 

    // Cache preloaded clips to avoid disk/hardware lag between notes
    private static final Map<String, Clip> clipCache = new HashMap<>();


    public static void main(String[] args) throws LineUnavailableException {
         String[] allFiles = {"do.wav", "re.wav", "mi.wav", "fa.wav", "sol.wav", "la.wav", "si.wav", "do-octave.wav"};
        
        // Preload all .wav files into memory before starting threads
        for (String file : allFiles) {
            File audioFile = new File(FOLDER_PATH + file);
            if (audioFile.exists()) {
                AudioInputStream stream = null;
                try {
                    stream = AudioSystem.getAudioInputStream(audioFile);
                    Clip clip = AudioSystem.getClip();
                    clip.open(stream);
                    clipCache.put(file, clip);
                } catch (UnsupportedAudioFileException ex) {
                    System.getLogger(Assignment5.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
                } catch (IOException ex) {
                    System.getLogger(Assignment5.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
                } finally {
                    try {
                        stream.close();
                    } catch (IOException ex) {
                        System.getLogger(Assignment5.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
                    }
                }
            }
        }
        
        System.out.println("Playing Simple Tone");
        String[] thread1Files = {"do.wav", "mi.wav", "sol.wav", "si.wav"};
        String[] thread2Files = {"re.wav", "fa.wav", "la.wav"};

        initThreads(thread1Files,thread2Files);
        
       
//        System.out.println("Playing Twinkle twinkle Tone");
        String[] thread1TwinkleFiles = {"do.wav", "sol.wav", "la.wav", "sol.wav", "fa.wav", "mi.wav", "re.wav",
        "sol.wav", "fa.wav", "mi.wav", "re.wav", "sol.wav", "fa.wav", "mi.wav",
        "do.wav", "sol.wav", "la.wav", "sol.wav", "fa.wav", "mi.wav", "re.wav"
        };

        String[] thread2TwinkleFiles = {
            "do.wav", "sol.wav", "la.wav", "fa.wav", "mi.wav", "re.wav", "do.wav",
            "sol.wav", "fa.wav", "mi.wav", "sol.wav", "fa.wav", "mi.wav", "re.wav",
            "do.wav", "sol.wav", "la.wav", "fa.wav", "mi.wav", "re.wav", "do.wav"
        };
        
//        initThreads(thread1TwinkleFiles,thread2TwinkleFiles);


    }
    
     private static void initThreads(String[] thread1Files, String[] thread2Files) {
        Thread t1 = new Thread(() -> playSequence(thread1Files, true), "Thread-1");
        Thread t2 = new Thread(() -> playSequence(thread2Files, false), "Thread-2");

        t1.start();
        t2.start();
    }
    
    private static void playSequence(String[] files, boolean isFirstThread) {
        try {
            for (String file : files) {
                synchronized (lock) {
                    while (isThread1Turn != isFirstThread) {
                        lock.wait();
                    }
                    playCachedWav(file);
                    Thread.sleep(NOTE_DELAY_MS); // Controls tempo instead of waiting for silent tail
                    isThread1Turn = !isThread1Turn;
                    lock.notify();
                }
            }

            finalNoteLatch.countDown();
            finalNoteLatch.await();

            // Note: Since two threads cannot play the exact same Clip instance simultaneously,
            // Thread 1 plays the cached clip while Thread 2 plays a fresh instance.
            if (isFirstThread) {
                playCachedWav("do-octave.wav");
            } else {
                playFreshWav("do-octave.wav");
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static void playCachedWav(String fileName) {
        Clip clip = clipCache.get(fileName);
        if (clip != null) {
            clip.stop();
            clip.setFramePosition(0); // Rewind to start instantly
            System.out.println(Thread.currentThread().getName() + " playing: " + fileName);
            clip.start();
        }
    }

    private static void playFreshWav(String fileName) {
        try {
            File audioFile = new File(FOLDER_PATH + fileName);
            AudioInputStream stream = AudioSystem.getAudioInputStream(audioFile);
            Clip clip = AudioSystem.getClip();
            clip.open(stream);
            clip.start();
        } catch (Exception e) {
            System.err.println("Error playing " + fileName + ": " + e.getMessage());
        }
    }
   


}
