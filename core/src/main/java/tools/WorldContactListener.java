package tools;

import com.badlogic.gdx.physics.box2d.Contact;
import com.badlogic.gdx.physics.box2d.ContactImpulse;
import com.badlogic.gdx.physics.box2d.ContactListener;
import com.badlogic.gdx.physics.box2d.Fixture;
import com.badlogic.gdx.physics.box2d.Manifold;
import world.Player;

public class WorldContactListener implements ContactListener {

    @Override
    public void beginContact(Contact contact) {
        Fixture fixA = contact.getFixtureA();
        Fixture fixB = contact.getFixtureB();

        Fixture playerFixture = null;
        Fixture objectFixture = null;

        if (fixA.getUserData() instanceof Player) {
            playerFixture = fixA;
            objectFixture = fixB;
        } else if (fixB.getUserData() instanceof Player) {
            playerFixture = fixB;
            objectFixture = fixA;
        }

        // If Elias is touching something...
        if (playerFixture != null && objectFixture != null && objectFixture.getUserData() != null) {
            Player player = (Player) playerFixture.getUserData();
            String objectTag = (String) objectFixture.getUserData();

            // 1. HAZARD COLLISION (Spikes)
            if (objectTag.equals("hazard")) {
                player.currentState = Player.State.DEAD;
            }
            // 2. MEMORY FRAGMENT COLLISION (The Goal)
            if (objectTag.equals("memory")) {
                player.currentState = Player.State.FINISHED;
            }

            // *** 3. THE FIX: SMART ITEM TRACKER ***
            // If the Tiled object name starts with "Item_" (e.g., "Item_Wrench")
            if (objectTag.startsWith("Item_")) {
                player.nearbyItem = objectTag; // Elias remembers WHICH item it is!
            }

            // *** 4. EXIT DOOR ZONE ***
            if (objectTag.equals("ExitDoor")) {
                player.isNearExitDoor = true;
            }
        }
    }

    @Override
    public void endContact(Contact contact) {
        Fixture fixA = contact.getFixtureA();
        Fixture fixB = contact.getFixtureB();

        Fixture playerFixture = null;
        Fixture objectFixture = null;

        if (fixA.getUserData() instanceof Player) {
            playerFixture = fixA;
            objectFixture = fixB;
        } else if (fixB.getUserData() instanceof Player) {
            playerFixture = fixB;
            objectFixture = fixA;
        }

        if (playerFixture != null && objectFixture != null && objectFixture.getUserData() != null) {
            Player player = (Player) playerFixture.getUserData();
            String objectTag = (String) objectFixture.getUserData();

            // *** TURN OFF ZONES WHEN HE LEAVES THEM ***
            if (objectTag.startsWith("Item_")) {
                player.nearbyItem = null; // He forgot the item
            }
            if (objectTag.equals("ExitDoor")) {
                player.isNearExitDoor = false;
            }
        }
    }

    @Override
    public void preSolve(Contact contact, Manifold oldManifold) {
        // --- THE SOFT PLATFORM MAGIC (Left Completely Untouched!) ---
        Fixture fixA = contact.getFixtureA();
        Fixture fixB = contact.getFixtureB();

        Fixture playerFixture = null;
        Fixture objectFixture = null;

        if (fixA.getUserData() instanceof Player) {
            playerFixture = fixA;
            objectFixture = fixB;
        } else if (fixB.getUserData() instanceof Player) {
            playerFixture = fixB;
            objectFixture = fixA;
        }

        if (playerFixture != null && objectFixture != null && objectFixture.getUserData() != null) {
            Player player = (Player) playerFixture.getUserData();
            String objectTag = (String) objectFixture.getUserData();

            if (objectTag.equals("soft_platform")) {
                // RULE 1: If Elias is Heavy Dropping, turn off the collision so he smashes right through
                if (player.isHeavyDropping) {
                    contact.setEnabled(false);
                }
                // RULE 2: If Elias is jumping UP through the bottom of the platform, let him pass
                else if (player.b2body.getLinearVelocity().y > 0) {
                    contact.setEnabled(false);
                }
            }
        }
    }

    @Override
    public void postSolve(Contact contact, ContactImpulse impulse) {}
}
