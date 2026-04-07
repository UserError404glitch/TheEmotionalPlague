package world;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.*;
import com.badlogic.gdx.utils.Array;
import com.mygdx.game.TheEmotionalPlague;

public class Player extends Sprite {
    // --- STATE MACHINE ---
    public enum State { STANDING, WALKING, RUNNING, JUMPING, FALLING, DASHING, WALL_SLIDING, DEAD, FINISHED }
    public State currentState;
    public State previousState;

    // --- PHYSICS & WORLD ---
    public World world;
    public Body b2body;
    public boolean isFacingRight;

    // *** ADD BLINK TRACKER ***
    private boolean isBlinking = false;
    // *** 2-SHADOW TRACKER ***
    private boolean midShadowSpawned = false;

    // --- ANIMATION TRACKER ---
    private float stateTimer;

    // --- ANIMATIONS ---
    private Animation<TextureRegion> playerIdle;
    private Animation<TextureRegion> playerWalk;
    private Animation<TextureRegion> playerRun;
    private Animation<TextureRegion> playerJump;
    private Animation<TextureRegion> playerFall;
    private Animation<TextureRegion> playerDash;
    private Animation<TextureRegion> playerInteract;

    // --- PROGRESSION FLAGS & ABILITIES ---
    public boolean canDash = false;
    public boolean canDoubleJump = false;
    public boolean canWallClimb = false;
    public boolean isHeavyDropping = false;

    // *** NEW: INTERACTION TRACKERS ***
    public String nearbyItem = null; // Will store "Item_Wrench", "Item_Watch", etc.
    public boolean isNearExitDoor = false;
    public boolean hasPlagueShadows = false; // Disables shadows during the Prologue

    // --- ABILITY TIMERS ---
    private float dashTimer = 0;
    public float wallJumpTimer = 0;
    private int jumpsRemaining = 1;
    private float dashCooldownTimer = 0;

    // --- SHADOWS ---
    public Array<ShadowElias> shadows;
    private float shadowSpawnTimer = 0;

    public Player(World world, int level) {
        this.world = world;
        currentState = State.STANDING;
        previousState = State.STANDING;
        isFacingRight = true;
        stateTimer = 0;

        // --- PHASE 1 LOGIC: No shadows if the level is 0! ---
        this.hasPlagueShadows = (level > 0);

        // --- SHADOW INITIALIZATION ---
        this.shadows = new Array<>();

        // --- THE SAVE FILE CHECKER ---
        try {
            tools.SaveManager.SaveData save = tools.SaveManager.loadGame();
            this.canDoubleJump = save.canDoubleJump;
            this.canDash = save.canDash;
            this.canWallClimb = save.canWallClimb;
        } catch (Exception e) {
            this.canDoubleJump = false;
            this.canDash = false;
            this.canWallClimb = false;
        }

        initAnimations();
        definePlayer();

        setBounds(0, 0, 16 / TheEmotionalPlague.PPM, 32 / TheEmotionalPlague.PPM);
        setRegion(playerIdle.getKeyFrame(stateTimer, true));
    }

    private void initAnimations() {
        playerIdle = createAnim("elias_idle", 4, 0.4f);
        playerWalk = createAnim("elias_walk", 4, 0.3f);
        playerRun = createAnim("elias_run", 5, 0.25f);
        playerJump = createAnim("elias_jump", 4, 0.25f);
        playerFall = createAnim("elias_fall", 2, 0.25f);
        playerDash = createAnim("elias_dash", 3, 0.2f);
        playerInteract = createAnim("elias_interact", 4, 0.3f);
    }

    private Animation<TextureRegion> createAnim(String fileName, int frameCount, float frameDuration) {
        Array<TextureRegion> frames = new Array<>();
        for (int i = 1; i <= frameCount; i++) {
            frames.add(new TextureRegion(new Texture("sprites/" + fileName + i + ".png")));
        }
        return new Animation<>(frameDuration, frames);
    }

    // --- SPAWN SHADOW HELPER ---
    public void spawnShadow() {
        // THE FIX: Do not spawn shadows during the Workshop 1 prologue!
        if (!hasPlagueShadows) return;

        ShadowElias shadow = new ShadowElias();
        shadow.spawn(new Vector2(getX(), getY()), this, isFacingRight);
        shadows.add(shadow);
    }

    // *** ADD DYNAMIC HITBOX SHIFTER ***
    private void changeHitbox(boolean shrink) {
        // 1. Delete all current fixtures on Elias
        Array<Fixture> fixtures = b2body.getFixtureList();
        for (int i = 0; i < fixtures.size; i++) {
            b2body.destroyFixture(fixtures.get(i));
        }

        // 2. Create the new shape
        FixtureDef fdef = new FixtureDef();
        PolygonShape shape = new PolygonShape();

        if (shrink) {
            // BLINKING: Smaller and PERFECTLY CENTERED (Vector2(0, 0))
            shape.setAsBox(4 / TheEmotionalPlague.PPM, 7 / TheEmotionalPlague.PPM, new Vector2(0, 0), 0);
        } else {
            // NORMAL: Your exact original 32-pixel high box with the downward offset
            shape.setAsBox(5 / TheEmotionalPlague.PPM, 11 / TheEmotionalPlague.PPM, new Vector2(0, -3 / TheEmotionalPlague.PPM), 0);
        }

        fdef.shape = shape;
        fdef.friction = 0f;
        fdef.restitution = 0f;

        // 3. Attach the new shape to Elias
        b2body.createFixture(fdef).setUserData(this);
        shape.dispose();
    }

    public void update(float dt) {
        setPosition(b2body.getPosition().x - getWidth() / 2, b2body.getPosition().y - getHeight() / 2);
        currentState = getState();

        // --- 1. CHECK IF TOUCHING A FLOOR OR SLOPE ---
        boolean isTouchingFloor = false;
        com.badlogic.gdx.utils.Array<Contact> contacts = world.getContactList();

        for (int i = 0; i < contacts.size; i++) {
            Contact contact = contacts.get(i);
            if (contact.isTouching() && (contact.getFixtureA().getBody() == b2body || contact.getFixtureB().getBody() == b2body)) {
                if (!contact.getFixtureA().isSensor() && !contact.getFixtureB().isSensor()) {

                    // --- THE NEW SPIDER-MAN FIX ---
                    float normalY = contact.getWorldManifold().getNormal().y;
                    if (normalY > 0.1f) {
                        isTouchingFloor = true;
                        break;
                    }
                }
            }
        }

        // --- 2. PERFECT STATIC CLING ---
        if (currentState == State.WALL_SLIDING) {
            b2body.setGravityScale(0f);

            if (Gdx.input.isKeyPressed(com.badlogic.gdx.Input.Keys.S)) {
                b2body.setLinearVelocity(b2body.getLinearVelocity().x, -1.5f);
            } else {
                b2body.setLinearVelocity(b2body.getLinearVelocity().x, 0f);
            }
        }
        else if (dashTimer > 0) {
            // *** ADD BLINK HITBOX START LOGIC ***
            if (!isBlinking) {
                isBlinking = true;
                changeHitbox(true);
            }
            // THIS TURNS OFF GRAVITY DURING BLINK
            b2body.setGravityScale(0f);

            // *** 2-SHADOW LOGIC (MIDDLE POINT) ***
            // Drops the 2nd shadow when the timer reaches halfway (0.125 is half of your 0.25)
            if (!midShadowSpawned && dashTimer <= 0.125f) {
                spawnShadow();
                midShadowSpawned = true;
            }

            // *** HOLD-TO-BLINK LOGIC ***
            // If the user RELEASES 'E', stop the blink immediately!
            if (!Gdx.input.isKeyPressed(com.badlogic.gdx.Input.Keys.E)) {
                dashTimer = 0; // Kills the timer early
                b2body.setLinearVelocity(0, 0); // Stops all momentum instantly
            }
        }
        else {
            // *** ADD BLINK HITBOX END LOGIC ***
            if (isBlinking) {
                isBlinking = false;
                changeHitbox(false);
                // *** NO INSTANT STOP HERE (He will slide naturally through the animations if the timer finished on its own) ***
            }
            // --- 3. ANTI-SLIDE MAGIC ---
            boolean isMoving = Gdx.input.isKeyPressed(com.badlogic.gdx.Input.Keys.A) || Gdx.input.isKeyPressed(com.badlogic.gdx.Input.Keys.D);

            if (isTouchingFloor && !isMoving && b2body.getLinearVelocity().y <= 0 && wallJumpTimer <= 0) {
                b2body.setLinearVelocity(0f, 0f);
                b2body.setGravityScale(0f);
            } else {
                b2body.setGravityScale(1f); // <-- GRAVITY LEFT COMPLETELY UNTOUCHED

                // *** THE FIXED ARTIFICIAL GRAVITY HACK ***
                // Now applies ANY time Elias is in the air (jumping up OR falling down)
                // This acts as a heavy anchor, keeping the jump fast but stopping him from flying too high.
                if ((currentState == State.JUMPING || currentState == State.FALLING) && !isHeavyDropping) {

                    // TWEAK THIS NUMBER: Increase it to lower jump height, decrease it to raise jump height!
                    float artificialPull = 0.01f;

                    b2body.setLinearVelocity(b2body.getLinearVelocity().x, b2body.getLinearVelocity().y - artificialPull);
                }

                // Normal falling cap (Increased to -8.0f to allow for the fast fall)
                if (!isHeavyDropping && b2body.getLinearVelocity().y < -6.5f) {
                    b2body.setLinearVelocity(b2body.getLinearVelocity().x, -6.5f);
                }
            }
        }

        updateTimers(dt);
        setRegion(getFrame(dt));

        if (currentState != previousState) {
            stateTimer = 0;
        } else {
            stateTimer += dt;
        }
        previousState = currentState;

        // --- UPDATE SHADOWS ---
        for (int i = 0; i < shadows.size; i++) {
            shadows.get(i).update(dt);
            if (!shadows.get(i).isActive()) {
                shadows.removeIndex(i);
                i--; // Adjust index so we don't skip the next shadow
            }
        }

        // --- WALL SLIDE TRAIL EFFECT ---
        if (currentState == State.WALL_SLIDING) {
            shadowSpawnTimer += dt;
            if (shadowSpawnTimer >= 0.08f) { // Slightly cleaner trail
                spawnShadow();
                shadowSpawnTimer = 0;
            }
        } else {
            shadowSpawnTimer = 0.08f;
        }
    }

    private TextureRegion getFrame(float dt) {
        TextureRegion region;
        switch (currentState) {
            case JUMPING: region = playerJump.getKeyFrame(stateTimer, false); break;
            case FALLING: region = playerFall.getKeyFrame(stateTimer, true); break;

            // --- THE FIX: FREEZE THE WALL CLING ---
            // Grabs exactly frame "0" of the fall animation and never loops!
            case WALL_SLIDING: region = playerFall.getKeyFrame(0, false); break;

            case WALKING: region = playerWalk.getKeyFrame(stateTimer, true); break;
            case RUNNING: region = playerRun.getKeyFrame(stateTimer, true); break;

            // --- DASH LOOP FIX ---
            // Set to "false" so it doesn't loop the dash animation wildy
            case DASHING: region = playerDash.getKeyFrame(stateTimer, false); break;

            case STANDING:
            default: region = playerIdle.getKeyFrame(stateTimer, true); break;
        }

        if ((!isFacingRight && !region.isFlipX()) || (isFacingRight && region.isFlipX())) {
            region.flip(true, false);
        }
        return region;
    }

    private State getState() {
        if (currentState == State.DEAD || currentState == State.FINISHED) return currentState;

        if (b2body.getLinearVelocity().x > 0.1f) isFacingRight = true;
        else if (b2body.getLinearVelocity().x < -0.1f) isFacingRight = false;

        boolean isTouchingWall = (b2body.getLinearVelocity().x == 0 && (Gdx.input.isKeyPressed(com.badlogic.gdx.Input.Keys.A) || Gdx.input.isKeyPressed(com.badlogic.gdx.Input.Keys.D)));

        // --- THE FLICKER FIX ---
        boolean isFallingOrClinging = (b2body.getLinearVelocity().y < -0.1f || currentState == State.WALL_SLIDING);

        if (canWallClimb && isTouchingWall && !isHeavyDropping && isFallingOrClinging) {
            jumpsRemaining = canDoubleJump ? 2 : 1;
            return State.WALL_SLIDING;
        } else if (dashTimer > 0) {
            return State.DASHING;
        }

        float vy = b2body.getLinearVelocity().y;
        if (vy > 0.0001f) {
            return State.JUMPING;
        } else if (vy < -0.0001f) {
            return State.FALLING;
        } else if (vy >= -0.0001f && vy <= 0.0001f && previousState == State.JUMPING) {
            return State.FALLING;
        }

        jumpsRemaining = canDoubleJump ? 2 : 1;
        isHeavyDropping = false;

        if (Math.abs(b2body.getLinearVelocity().x) > 2.0f) return State.RUNNING;
        else if (Math.abs(b2body.getLinearVelocity().x) > 0.1f) return State.WALKING;
        else return State.STANDING;
    }

    private void definePlayer() {
        BodyDef bdef = new BodyDef();
        bdef.position.set(100 / TheEmotionalPlague.PPM, 100 / TheEmotionalPlague.PPM);
        bdef.type = BodyDef.BodyType.DynamicBody;

        bdef.fixedRotation = true;

        b2body = world.createBody(bdef);

        // Use normal hitbox initially
        changeHitbox(false);
    }

    public void jump() {
        if (currentState == State.DASHING || isHeavyDropping) return;

        // --- THE ARCHED WALL JUMP ---
        if (currentState == State.WALL_SLIDING) {
            spawnShadow(); // SPAWN WALL JUMP SHADOW!

            float velocityX = isFacingRight ? -.8f : .8f;
            float velocityY = 2.5f;

            b2body.setLinearVelocity(velocityX, velocityY);

            isFacingRight = !isFacingRight;

            // --- DOUBLE JUMP RESTORED ---
            jumpsRemaining = canDoubleJump ? 1 : 0;

            wallJumpTimer = 0.075f; // <-- LEFT EXACTLY AS YOU HAD IT
            return;
        }

        if ((currentState == State.JUMPING || currentState == State.FALLING) && !canDoubleJump) {
            return;
        }

        // --- NORMAL / DOUBLE JUMP ---
        if (jumpsRemaining > 0 && currentState != State.WALL_SLIDING) {

            // If he is already in the air, this is a double jump!
            if (currentState == State.JUMPING || currentState == State.FALLING) {
                spawnShadow(); // SPAWN DOUBLE JUMP SHADOW!
            }

            b2body.setLinearVelocity(b2body.getLinearVelocity().x, 2.75f); // <-- FASTER JUMP BURST
            jumpsRemaining--;
        }
    }

    public void dash() {
        if (!canDash || dashTimer > 0 || dashCooldownTimer > 0 || isHeavyDropping) return;

        // --- BLINK SPEED FIX ---
        dashTimer = 0.25f; // Extremely short duration
        dashCooldownTimer = 1.0f;

        // *** 2-SHADOW LOGIC (START POINT) ***
        spawnShadow(); // Drops the first shadow the exact moment you press E!
        midShadowSpawned = false; // Reset the tracker for the 2nd shadow

        float dashForce = 2.0f; // Extremely high force

        float dashX = isFacingRight ? dashForce : -dashForce;

        b2body.setLinearVelocity(0, 0); // Reset vertical speed so he blinks straight
        b2body.applyLinearImpulse(new Vector2(dashX, 0), b2body.getWorldCenter(), true);
    }

    private void updateTimers(float dt) {
        if (dashTimer > 0) dashTimer -= dt;
        if (wallJumpTimer > 0) wallJumpTimer -= dt;
        if (dashCooldownTimer > 0) dashCooldownTimer -= dt;
    }

    @Override
    public void draw(com.badlogic.gdx.graphics.g2d.Batch batch) {
        // Draw all fading shadows first so they appear behind Elias
        for (ShadowElias shadow : shadows) {
            shadow.draw(batch);
        }
        // Draw the real Elias on top
        super.draw(batch);
    }
}
