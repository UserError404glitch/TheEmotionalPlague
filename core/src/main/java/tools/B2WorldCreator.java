package tools;

import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.objects.PolylineMapObject;
import com.badlogic.gdx.maps.objects.PolygonMapObject;
import com.badlogic.gdx.maps.objects.EllipseMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.math.Polyline;
import com.badlogic.gdx.math.Polygon;
import com.badlogic.gdx.math.Ellipse;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.ChainShape;
import com.badlogic.gdx.physics.box2d.CircleShape;
import com.badlogic.gdx.physics.box2d.FixtureDef;
import com.badlogic.gdx.physics.box2d.PolygonShape;
import com.badlogic.gdx.physics.box2d.World;
import com.mygdx.game.TheEmotionalPlague;

public class B2WorldCreator {

    public B2WorldCreator(World world, TiledMap map) {
        BodyDef bdef = new BodyDef();
        PolygonShape shape = new PolygonShape();
        FixtureDef fdef = new FixtureDef();
        Body body;

        // --- LAYER: THE GROUND & WALLS ---
        if (map.getLayers().get("Ground") != null) {

            // 1. Parse all standard Box/Rectangle shapes
            for (MapObject object : map.getLayers().get("Ground").getObjects().getByType(RectangleMapObject.class)) {
                Rectangle rect = ((RectangleMapObject) object).getRectangle();

                bdef.type = BodyDef.BodyType.StaticBody;
                bdef.position.set((rect.getX() + rect.getWidth() / 2) / TheEmotionalPlague.PPM,
                    (rect.getY() + rect.getHeight() / 2) / TheEmotionalPlague.PPM);

                body = world.createBody(bdef);
                shape.setAsBox(rect.getWidth() / 2 / TheEmotionalPlague.PPM,
                    rect.getHeight() / 2 / TheEmotionalPlague.PPM);

                fdef.shape = shape;
                fdef.friction = 0f;
                body.createFixture(fdef);
            }

            // 2. Parse all Diagonal Lines (Polylines) for slopes
            for (MapObject object : map.getLayers().get("Ground").getObjects().getByType(PolylineMapObject.class)) {
                PolylineMapObject polylineObject = (PolylineMapObject) object;
                Polyline polyline = polylineObject.getPolyline();

                float[] vertices = polyline.getTransformedVertices();
                Vector2[] worldVertices = new Vector2[vertices.length / 2];

                for (int i = 0; i < vertices.length / 2; ++i) {
                    worldVertices[i] = new Vector2();
                    worldVertices[i].x = vertices[i * 2] / TheEmotionalPlague.PPM;
                    worldVertices[i].y = vertices[i * 2 + 1] / TheEmotionalPlague.PPM;
                }

                ChainShape chainShape = new ChainShape();
                chainShape.createChain(worldVertices);

                bdef.type = BodyDef.BodyType.StaticBody;
                bdef.position.set(0, 0);

                body = world.createBody(bdef);
                fdef.shape = chainShape;
                fdef.friction = 0f;

                body.createFixture(fdef);
                chainShape.dispose();
            }

            // 3. Parse Polygons (Closed shapes drawn in Tiled)
            for (MapObject object : map.getLayers().get("Ground").getObjects().getByType(PolygonMapObject.class)) {
                PolygonMapObject polygonObject = (PolygonMapObject) object;
                Polygon polygon = polygonObject.getPolygon();

                float[] vertices = polygon.getTransformedVertices();
                Vector2[] worldVertices = new Vector2[vertices.length / 2];

                for (int i = 0; i < vertices.length / 2; ++i) {
                    worldVertices[i] = new Vector2();
                    worldVertices[i].x = vertices[i * 2] / TheEmotionalPlague.PPM;
                    worldVertices[i].y = vertices[i * 2 + 1] / TheEmotionalPlague.PPM;
                }

                PolygonShape polyShape = new PolygonShape();
                polyShape.set(worldVertices);

                bdef.type = BodyDef.BodyType.StaticBody;
                bdef.position.set(0, 0);

                body = world.createBody(bdef);
                fdef.shape = polyShape;
                fdef.friction = 1.0f;

                body.createFixture(fdef);
                polyShape.dispose();
            }
        }

        // --- LAYER: THE GOAL (MEMORY FRAGMENT) ---
        if (map.getLayers().get("Goal") != null) {
            for (MapObject object : map.getLayers().get("Goal").getObjects().getByType(RectangleMapObject.class)) {
                Rectangle rect = ((RectangleMapObject) object).getRectangle();

                bdef.type = BodyDef.BodyType.StaticBody;
                bdef.position.set((rect.getX() + rect.getWidth() / 2) / TheEmotionalPlague.PPM,
                    (rect.getY() + rect.getHeight() / 2) / TheEmotionalPlague.PPM);

                body = world.createBody(bdef);
                shape.setAsBox(rect.getWidth() / 2 / TheEmotionalPlague.PPM, rect.getHeight() / 2 / TheEmotionalPlague.PPM);
                fdef.shape = shape;

                fdef.isSensor = true;
                body.createFixture(fdef).setUserData("memory");
            }
        }

        // --- LAYER: THE SPIKES / HAZARDS ---
        if (map.getLayers().get("Hazards") != null) {

            // 1. RECTANGLE HAZARDS
            for (MapObject object : map.getLayers().get("Hazards").getObjects().getByType(RectangleMapObject.class)) {
                Rectangle rect = ((RectangleMapObject) object).getRectangle();

                bdef.type = BodyDef.BodyType.StaticBody;
                bdef.position.set((rect.getX() + rect.getWidth() / 2) / TheEmotionalPlague.PPM,
                    (rect.getY() + rect.getHeight() / 2) / TheEmotionalPlague.PPM);

                body = world.createBody(bdef);
                shape.setAsBox(rect.getWidth() / 2 / TheEmotionalPlague.PPM,
                    rect.getHeight() / 2 / TheEmotionalPlague.PPM);

                fdef.shape = shape;
                fdef.isSensor = false;
                body.createFixture(fdef).setUserData("hazard");
            }

            // 2. ELLIPSE HAZARDS
            for (MapObject object : map.getLayers().get("Hazards").getObjects().getByType(EllipseMapObject.class)) {
                Ellipse ellipse = ((EllipseMapObject) object).getEllipse();

                bdef.type = BodyDef.BodyType.StaticBody;

                float centerX = (ellipse.x + ellipse.width / 2) / TheEmotionalPlague.PPM;
                float centerY = (ellipse.y + ellipse.height / 2) / TheEmotionalPlague.PPM;
                bdef.position.set(centerX, centerY);

                body = world.createBody(bdef);

                CircleShape circleShape = new CircleShape();
                circleShape.setRadius((ellipse.width / 2) / TheEmotionalPlague.PPM);

                fdef.shape = circleShape;
                fdef.isSensor = true;

                body.createFixture(fdef).setUserData("hazard");
                circleShape.dispose();
            }
        }

        // --- LAYER: THE SOFT PLATFORMS ---
        if (map.getLayers().get("SoftPlatforms") != null) {
            for (MapObject object : map.getLayers().get("SoftPlatforms").getObjects().getByType(RectangleMapObject.class)) {
                Rectangle rect = ((RectangleMapObject) object).getRectangle();

                bdef.type = BodyDef.BodyType.StaticBody;
                bdef.position.set((rect.getX() + rect.getWidth() / 2) / TheEmotionalPlague.PPM,
                    (rect.getY() + rect.getHeight() / 2) / TheEmotionalPlague.PPM);

                body = world.createBody(bdef);
                shape.setAsBox(rect.getWidth() / 2 / TheEmotionalPlague.PPM,
                    rect.getHeight() / 2 / TheEmotionalPlague.PPM);

                fdef.shape = shape;
                body.createFixture(fdef).setUserData("soft_platform");
            }
        }

        // --- NEW LAYER: SENSORS (For Leo, the Wrench, the Exit Doors, etc.) ---
        if (map.getLayers().get("Sensors") != null) {
            for (MapObject object : map.getLayers().get("Sensors").getObjects().getByType(RectangleMapObject.class)) {
                Rectangle rect = ((RectangleMapObject) object).getRectangle();

                bdef.type = BodyDef.BodyType.StaticBody;
                bdef.position.set((rect.getX() + rect.getWidth() / 2) / TheEmotionalPlague.PPM,
                    (rect.getY() + rect.getHeight() / 2) / TheEmotionalPlague.PPM);

                body = world.createBody(bdef);
                shape.setAsBox(rect.getWidth() / 2 / TheEmotionalPlague.PPM,
                    rect.getHeight() / 2 / TheEmotionalPlague.PPM);

                fdef.shape = shape;
                fdef.isSensor = true; // Automatically makes it pass-through so Elias can stand inside it to press Q

                // --- THE FIX: BULLETPROOF TMX READING ---
                // It now checks "Name", then "Class", then "Type" just in case you put it in the wrong box!
                String objectName = "unnamed_sensor";
                if (object.getName() != null && !object.getName().isEmpty()) {
                    objectName = object.getName();
                } else if (object.getProperties().containsKey("class")) {
                    objectName = object.getProperties().get("class", String.class);
                } else if (object.getProperties().containsKey("type")) {
                    objectName = object.getProperties().get("type", String.class);
                }

                body.createFixture(fdef).setUserData(objectName);
            }
        }

        shape.dispose();
    }
}
