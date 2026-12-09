package com.otalona.neondash;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.PerspectiveCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.VertexAttributes;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator.FreeTypeFontParameter;
import com.badlogic.gdx.graphics.g3d.Attribute;
import com.badlogic.gdx.graphics.g3d.Environment;
import com.badlogic.gdx.graphics.g3d.Material;
import com.badlogic.gdx.graphics.g3d.Model;
import com.badlogic.gdx.graphics.g3d.ModelBatch;
import com.badlogic.gdx.graphics.g3d.ModelInstance;
import com.badlogic.gdx.graphics.g3d.attributes.BlendingAttribute;
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute;
import com.badlogic.gdx.graphics.g3d.attributes.TextureAttribute;
import com.badlogic.gdx.graphics.g3d.environment.DirectionalLight;
import com.badlogic.gdx.graphics.g3d.utils.MeshPartBuilder;
import com.badlogic.gdx.graphics.g3d.utils.ModelBuilder;
import com.badlogic.gdx.graphics.g3d.loader.ObjLoader;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.math.collision.BoundingBox;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ScreenUtils;
import java.util.Iterator;
import java.util.Random;
import net.mgsx.gltf.loaders.gltf.GLTFLoader;
import net.mgsx.gltf.scene3d.attributes.PBRColorAttribute;
import net.mgsx.gltf.scene3d.attributes.PBRTextureAttribute;
import net.mgsx.gltf.scene3d.scene.SceneAsset;

/** Neon Dash 3D: a touch-controlled endless runner built with libGDX. */
public class NeonDashGame extends ApplicationAdapter {
    private static final float[] LANES = {-2.1f, 0f, 2.1f};
    private static final Color[] SKIN_COLORS = {
        new Color(0.12f, 0.95f, 0.8f, 1f), new Color(0.72f, 0.48f, 1f, 1f),
        new Color(1f, 0.35f, 0.58f, 1f), new Color(1f, 0.72f, 0.2f, 1f)
    };
    private static final String[] SKIN_NAMES = {"TURQUESA", "VIOLETA", "MAGENTA", "DOURADO"};
    /** Shared UI colors, allocated once and reused every frame: the HUD
     *  used to build a new Color for almost every label, button and panel,
     *  dozens of allocations per frame that kept the garbage collector
     *  busy mid-race. */
    private static final Color COL_PANEL = new Color(0.02f, 0.04f, 0.1f, 0.72f);
    private static final Color COL_BTN = new Color(0.04f, 0.08f, 0.16f, 0.85f);
    private static final Color COL_GOLD = new Color(1f, 0.8f, 0.25f, 1f);
    private static final Color COL_DIM = new Color(0.72f, 0.84f, 1f, 1f);
    private static final Color COL_PURPLE = new Color(0.48f, 0.28f, 0.85f, 1f);
    private static final Color COL_CYAN = new Color(0.22f, 1f, 0.86f, 1f);
    private static final Color COL_DEV = new Color(0.6f, 0.72f, 0.9f, 1f);
    private static final Color COL_DARK_PANEL = new Color(0.015f, 0.025f, 0.08f, 1f);
    private static final Color COL_HEADER = new Color(0.015f, 0.025f, 0.08f, 0.90f);
    private static final Color COL_PINK = new Color(1f, 0.38f, 0.65f, 1f);
    private static final Color COL_CARD = new Color(0.025f, 0.045f, 0.12f, 0.94f);
    private static final Color COL_DISTRICT = new Color(0.62f, 0.83f, 1f, 1f);
    private static final Color COL_SHIELD = new Color(0.3f, 0.85f, 1f, 1f);
    private static final Color COL_MAGNET = new Color(1f, 0.45f, 0.8f, 1f);
    private static final Color COL_DOUBLE = new Color(0.65f, 1f, 0.45f, 1f);
    private static final Color COL_SLOW = new Color(0.6f, 0.95f, 1f, 1f);
    private static final Color COL_STAR = new Color(1f, 0.62f, 0.1f, 1f);
    private static final Color COL_STATUS = new Color(0.77f, 0.84f, 1f, 1f);
    private static final Color COL_TAB_ON = new Color(0.12f, 0.8f, 0.95f, 1f);
    private static final Color COL_TAB_OFF = new Color(0.10f, 0.16f, 0.28f, 1f);
    private static final Color SHOOT_READY = new Color(1f, 0.38f, 0.2f, 1f);
    private static final Color SHOOT_COOL = new Color(0.5f, 0.22f, 0.16f, 0.85f);
    /** Backdrop tint per district (was a new Color every frame). */
    private static final Color[] ZONE_TINT = {
        Color.WHITE,
        new Color(0.82f, 0.78f, 1f, 1f), new Color(0.75f, 1f, 0.9f, 1f),
        new Color(1f, 0.76f, 0.9f, 1f), new Color(1f, 0.85f, 0.6f, 1f),
        new Color(0.8f, 1f, 0.85f, 1f)
    };
    private static final int[] SKIN_PRICES = {0, 60, 120, 200};
    private static final int COIN = 0, SHIELD = 1, MAGNET = 2, DOUBLE_SCORE = 3, SLOW = 4, STAR = 5, ITEM_BOX = 6;
    /** Vehicle definitions (data table — new vehicles/DLCs plug in here):
     *  name, fictional brand, price in coins, lane-change speed, top-speed factor. */
    private static final String[] VEHICLE_NAMES = {"COMETA", "TUCANO", "BRISA 1.0", "FALCÃO GT"};
    private static final String[] VEHICLE_BRANDS = {"ÓRBITA", "TUCANO", "BRISA MOTORS", "FALCÃO"};
    private static final int[] VEHICLE_PRICES = {0, 0, 150, 300};
    private static final float[] VEHICLE_LANE_SPEED = {12f, 16f, 12f, 12f};
    private static final float[] VEHICLE_SPEED = {1.00f, 0.97f, 1.00f, 1.08f};
    private static final int OBS_LOW = 0, OBS_TALL = 1, OBS_MOVER = 2, OBS_WALL = 3;

    /** Track shape (1.7.0): the road curves and rises/falls with the distance
     *  travelled (track coordinate s). s is a material coordinate of the
     *  track — an object keeps its s while it scrolls toward the camera —
     *  so the shape never morphs while you play. Curves and hills grow
     *  gently with distance (capped), so the first seconds stay almost
     *  straight and the road gets livelier as the run goes on. */
    private float trackCenterX(float s) {
        float a = Math.min(3.2f, 0.3f + s * 0.006f);
        return a * (float)Math.sin(s * 0.035f) + a * 0.5f * (float)Math.sin(s * 0.013f + 2.0f);
    }
    private float trackSlopeY(float s) {
        float a = Math.min(1.4f, 0.25f + s * 0.002f);
        return a * (float)Math.sin(s * 0.028f + 0.9f);
    }
    private float trackCurveSlope(float s) {
        float a = Math.min(3.2f, 0.3f + s * 0.006f);
        return a * 0.035f * (float)Math.cos(s * 0.035f)
            + a * 0.5f * 0.013f * (float)Math.cos(s * 0.013f + 2.0f);
    }
    /** Track coordinate of a world z: the player's own s is worldScroll. */
    private float trackDist(float z) { return worldScroll + 1.1f - z; }
    private static final String[] DISTRICTS = {
        "METRO NEON", "VALE CRISTAL", "PORTO CIBERNETICO", "CIDADE AURORA",
        "ZONA INDUSTRIAL", "JARDIM VERTICAL"
    };
    private static final Color[] SKY = {
        new Color(0.018f, 0.035f, 0.085f, 1f), new Color(0.06f, 0.025f, 0.12f, 1f),
        new Color(0.015f, 0.075f, 0.095f, 1f), new Color(0.10f, 0.035f, 0.10f, 1f),
        new Color(0.10f, 0.06f, 0.02f, 1f), new Color(0.01f, 0.08f, 0.04f, 1f)
    };
    private static final Color[] NEON = {
        new Color(0.08f, 0.88f, 0.82f, 1f), new Color(0.68f, 0.35f, 1f, 1f),
        new Color(0.15f, 0.92f, 0.72f, 1f), new Color(1f, 0.38f, 0.70f, 1f),
        new Color(1f, 0.55f, 0.15f, 1f), new Color(0.45f, 1f, 0.35f, 1f)
    };
    /** Per-district building profile: min/max height and max extra width. */
    private static final float[] ZONE_H_MIN = {6f, 8f, 5f, 7f, 4f, 9f};
    private static final float[] ZONE_H_MAX = {23f, 20f, 18f, 22f, 13f, 26f};
    private static final float[] ZONE_W_MAX = {2.4f, 2.0f, 2.8f, 2.2f, 3.2f, 1.8f};

    private enum State { SPLASH, MENU, PLAYING, PAUSED, GAME_OVER, GARAGE }
    private final Random random = new Random();
    private final Array<Obstacle> obstacles = new Array<>();
    private final Array<Pickup> pickups = new Array<>();
    private final Array<Building> buildings = new Array<>();
    private final Array<ModelInstance> roadSegments = new Array<>();
    private final float[] roadSegZ = new float[20];
    private final Array<ModelInstance> railSegments = new Array<>();
    private final float[] railSegZ = new float[16];
    private final Array<ModelInstance> archPillarsL = new Array<>();
    private final Array<ModelInstance> archPillarsR = new Array<>();
    private final Array<ModelInstance> archBeams = new Array<>();
    private final float[] archZ = new float[8];
    private final Array<ModelInstance> posts = new Array<>();
    private final Array<ModelInstance> postLamps = new Array<>();
    private final float[] postZ = new float[12];
    private final Array<Particle> particles = new Array<>();
    private final Array<Projectile> projectiles = new Array<>();
    private final Array<Burst> bursts = new Array<>();
    private final Array<Rival> rivals = new Array<>();
    private float shootCooldown;
    private int finalPosition = 4;
    private final Vector3 tmpV = new Vector3();
    /** Reused every frame instead of allocating: one GlyphLayout for all
     *  centred/right-aligned text, and two scratch Colors for the few
     *  labels whose colour changes every frame (glow, banner fade). */
    private final GlyphLayout layoutScratch = new GlyphLayout();
    private final Color colorScratch = new Color();
    private final Color colorScratch2 = new Color();
    /** Graphics mode: false = NORMAL (the current look), true = LEVE
     *  (fewer draw calls and effects, for weaker phones). Saved in
     *  Preferences, toggled from the menu and the pause screen. */
    private boolean graphicsLite;
    private int frameCount;
    /** District whose rail/arch colours are currently applied: the rail
     *  material and arch neon are only rebuilt when the district changes,
     *  not every frame. */
    private int appliedZone = -1;
    /** Pools: projectiles and explosions are reused instead of allocating
     *  a new ModelInstance every shot / every explosion. */
    private final Array<Projectile> projectilePool = new Array<>();
    private final Array<Burst> burstPool = new Array<>();

    private PerspectiveCamera camera;
    private ModelBatch modelBatch;
    private Environment environment;
    private SpriteBatch uiBatch;
    private BitmapFont font;
    private BitmapFont titleFont;
    /** 15 / basePx of the active fonts: converts the old draw-scale units
     *  (tuned for the 15px default font) to the generated fonts (40px UI,
     *  64px title). Stays 1 when the default font is in use. */
    private float fontScaleFactor = 1f;
    private float titleScaleFactor = 1f;
    private Music menuMusic, raceMusic;
    private boolean musicMuted;
    private Texture pixel, skylineTexture, logoTexture;
    private float splashTimer, uiTime;
    private Model playerModel, cockpitModel, wingModel, noseModel, engineModel, lampModel;
    private Model lowObstacleModel, tallObstacleModel, coinModel, shieldModel, magnetModel, doubleModel;
    private Model slowModel, starModel, moverModel, wallModel;
    private Model buildingModel, buildingLightModel;
    private Model buildingLargeModel, buildingSmallModel, buildingMediumModel, crateModel;
    // 1.7.0 — visual completo: pista segmentada com curva/ladeira, arcos,
    // postes, partículas, projéteis, caixas de item e veículos detalhados.
    private Model roadSegmentModel, railSegmentModel;
    private Model archPillarModel, archBeamModel, postModel, postLampModel, particleModel;
    private Model projectileModel, burstModel, itemBoxModel;
    private Model kartModel, compactModel, sportModel;
    private Texture roadTexture;
    private final Vector3 buildingLargeMin = new Vector3(), buildingLargeSize = new Vector3();
    private final Vector3 buildingSmallMin = new Vector3(), buildingSmallSize = new Vector3();
    private final Vector3 buildingMediumMin = new Vector3(), buildingMediumSize = new Vector3();
    private final Vector3 crateMin = new Vector3(), crateSize = new Vector3();
    private static final Vector3 UNIT_MIN = new Vector3(-0.5f, -0.5f, -0.5f);
    private static final Vector3 UNIT_SIZE = new Vector3(1f, 1f, 1f);
    private Model shadowModel;
    private ModelInstance playerShadow;
    private final BlendingAttribute playerShadowBlending =
        new BlendingAttribute(true, GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA, 0.45f);
    private float camX = 0f, camFov = 66f;
    private final Color fogScratch = new Color();
    private Model importedShipModel;
    private ModelInstance player, cockpit, leftWing, rightWing, nose;
    private ModelInstance leftEngine, rightEngine, leftLamp, rightLamp;
    private ModelInstance importedShip;
    private final Vector3 shipCenter = new Vector3();
    private float shipScale = 1f;
    /** Detailed ground vehicles (1.7.0): each vehicle is ONE multi-part
     *  model (body, cabin/glass, wheels with hubcaps, spoiler, lights,
     *  underglow, exhausts, grille/bumpers) built from primitives, so each
     *  one is recognisable from afar. The player owns one instance per
     *  vehicle type; rivals own one each, tinted with their own colour.
     *  The ship keeps its imported OBJ model. */
    private final ModelInstance[] vehicleInstances = new ModelInstance[3];
    private int selectedVehicle;
    private boolean[] unlockedVehicles = {true, true, false, false};
    private boolean garageVehiclesTab = true;
    private State state = State.SPLASH;
    private float playerX, playerY, jumpTimer, spawnTimer, elapsed, speed = 11.5f;
    private float shieldTimer, magnetTimer, doubleTimer, slowTimer, starTimer, worldScroll;
    private float currentSpeed = 11.5f, districtBannerTimer;
    private int shownZone = -1;
    private int lane = 1, score, best, runCoins, totalCoins, selectedSkin, zone;
    private boolean[] unlockedSkins = {true, false, false, false};
    private int touchStartX, touchStartY;

    @Override public void create() {
        // Cap the frame rate at 60: on 120 Hz phones (like the Poco X6)
        // the game would otherwise render up to 120 frames per second,
        // doubling the GPU/CPU work for no visible gain in a runner.
        Gdx.graphics.setForegroundFPS(60);
        modelBatch = new ModelBatch();
        uiBatch = new SpriteBatch();
        font = new BitmapFont();
        font.getData().setScale(1.12f);
        loadFonts();
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        pixel = new Texture(pixmap);
        pixmap.dispose();
        // Mipmaps on: the 1024x1536 backdrop is minified to the screen
        // every frame, and without mipmaps that thrashes the texture cache.
        skylineTexture = new Texture(Gdx.files.internal("background/neon-city.jpg"), true);
        skylineTexture.setFilter(TextureFilter.MipMapLinearLinear, TextureFilter.Linear);
        loadLogo();

        camera = new PerspectiveCamera(66f, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        camera.position.set(0f, 4.4f, 10.2f);
        camera.lookAt(0f, 0.7f, -10f);
        camera.near = 0.1f;
        camera.far = 100f;
        camera.update();

        environment = new Environment();
        environment.set(new ColorAttribute(ColorAttribute.AmbientLight, 0.72f, 0.78f, 0.95f, 1f));
        environment.add(new DirectionalLight().set(0.92f, 0.94f, 1f, -0.45f, -1f, -0.3f));
        loadGltfModels();
        buildWorld();
        loadImportedShip();
        loadProgress();
        tintImportedShip();
        tintVehicle();
        loadMusic();
        installInput();
        updatePlayer(0f);
    }

    private void buildWorld() {
        ModelBuilder b = new ModelBuilder();
        long attrs = VertexAttributes.Usage.Position | VertexAttributes.Usage.Normal;
        roadTexture = makeRoadTexture();
        roadSegmentModel = b.createBox(9.2f, 0.35f, 4.6f,
            new Material(TextureAttribute.createDiffuse(roadTexture)), attrs);
        railSegmentModel = b.createBox(0.13f, 0.18f, 4.8f, mat(NEON[0]), attrs);
        archPillarModel = b.createBox(0.28f, 4.4f, 0.28f,
            new Material(ColorAttribute.createDiffuse(new Color(0.05f, 0.07f, 0.14f, 1f)),
                ColorAttribute.createEmissive(new Color(NEON[0]))), attrs);
        archBeamModel = b.createBox(9.7f, 0.28f, 0.28f,
            new Material(ColorAttribute.createDiffuse(new Color(0.05f, 0.07f, 0.14f, 1f)),
                ColorAttribute.createEmissive(new Color(NEON[0]))), attrs);
        postModel = b.createBox(0.12f, 3.4f, 0.12f, mat(new Color(0.06f, 0.08f, 0.16f, 1f)), attrs);
        postLampModel = b.createBox(0.55f, 0.12f, 0.12f,
            new Material(ColorAttribute.createDiffuse(Color.WHITE),
                ColorAttribute.createEmissive(new Color(1f, 0.85f, 0.5f, 1f))), attrs);
        particleModel = b.createBox(0.06f, 0.06f, 1.4f,
            new Material(ColorAttribute.createDiffuse(new Color(0.6f, 0.95f, 1f, 1f)),
                ColorAttribute.createEmissive(new Color(0.5f, 0.9f, 1f, 1f))), attrs);
        projectileModel = b.createBox(0.16f, 0.16f, 0.95f,
            new Material(ColorAttribute.createDiffuse(new Color(0.4f, 0.95f, 1f, 1f)),
                ColorAttribute.createEmissive(new Color(0.4f, 0.95f, 1f, 1f))), attrs);
        burstModel = b.createBox(0.22f, 0.22f, 0.22f,
            new Material(ColorAttribute.createDiffuse(new Color(1f, 0.75f, 0.25f, 1f)),
                ColorAttribute.createEmissive(new Color(1f, 0.6f, 0.15f, 1f))), attrs);
        itemBoxModel = b.createBox(0.85f, 0.85f, 0.85f,
            new Material(ColorAttribute.createDiffuse(new Color(0.15f, 0.8f, 1f, 1f)),
                ColorAttribute.createEmissive(new Color(0.1f, 0.65f, 1f, 1f))), attrs);
        playerModel = b.createSphere(0.90f, 0.30f, 1.42f, 24, 16, mat(SKIN_COLORS[0]), attrs);
        cockpitModel = b.createSphere(0.43f, 0.30f, 0.70f, 20, 14, mat(new Color(0.08f, 0.22f, 0.48f, 1f)), attrs);
        noseModel = b.createCone(0.88f, 0.40f, 0.88f, 16, mat(SKIN_COLORS[0]), attrs);
        wingModel = b.createBox(0.74f, 0.085f, 0.62f, mat(new Color(0.24f, 0.91f, 1f, 1f)), attrs);
        engineModel = b.createCylinder(0.30f, 0.58f, 0.30f, 16, mat(new Color(0.12f, 0.22f, 0.42f, 1f)), attrs);
        lampModel = b.createBox(0.22f, 0.075f, 0.12f, mat(new Color(0.50f, 1f, 0.96f, 1f)), attrs);
        lowObstacleModel = buildTexturedObstacle(b, 1.35f, 0.82f, 0.95f,
            new Color(1f, 0.22f, 0.48f, 1f), new Color(0.3f, 1f, 0.9f, 1f));
        tallObstacleModel = buildTexturedObstacle(b, 1.2f, 2.8f, 0.9f,
            new Color(0.98f, 0.24f, 0.38f, 1f), new Color(0.3f, 1f, 0.9f, 1f));
        coinModel = b.createCylinder(0.64f, 0.22f, 0.64f, 18, new Material(
            ColorAttribute.createDiffuse(new Color(1f, 0.77f, 0.18f, 1f)),
            ColorAttribute.createEmissive(new Color(0.55f, 0.38f, 0.05f, 1f))), attrs);
        shieldModel = b.createSphere(0.78f, 0.78f, 0.78f, 16, 12, mat(new Color(0.15f, 0.72f, 1f, 1f)), attrs);
        magnetModel = b.createSphere(0.78f, 0.78f, 0.78f, 16, 12, mat(new Color(1f, 0.25f, 0.68f, 1f)), attrs);
        doubleModel = b.createSphere(0.78f, 0.78f, 0.78f, 16, 12, mat(new Color(0.55f, 1f, 0.38f, 1f)), attrs);
        slowModel = b.createSphere(0.78f, 0.78f, 0.78f, 16, 12, mat(new Color(0.55f, 0.9f, 1f, 1f)), attrs);
        starModel = b.createSphere(0.78f, 0.78f, 0.78f, 16, 12, mat(COL_STAR), attrs);
        moverModel = buildTexturedObstacle(b, 1.2f, 2.8f, 0.9f,
            new Color(1f, 0.55f, 0.15f, 1f), new Color(1f, 0.9f, 0.4f, 1f));
        wallModel = buildTexturedObstacle(b, 4.4f, 2.8f, 0.9f,
            new Color(0.85f, 0.2f, 0.75f, 1f), new Color(0.3f, 1f, 0.9f, 1f));
        buildingModel = b.createBox(1f, 1f, 1f, mat(new Color(0.10f, 0.14f, 0.3f, 1f)), attrs);
        buildingLightModel = b.createBox(0.1f, 1f, 0.06f, mat(new Color(0.12f, 0.8f, 1f, 1f)), attrs);
        shadowModel = b.createCylinder(1.8f, 0.02f, 1.8f, 16, new Material(
            new BlendingAttribute(true, GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA, 0.45f),
            ColorAttribute.createDiffuse(new Color(0f, 0f, 0f, 1f))), attrs);
        playerShadow = new ModelInstance(shadowModel);
        playerShadow.materials.set(0, new Material(playerShadowBlending,
            ColorAttribute.createDiffuse(new Color(0f, 0f, 0f, 1f))));
        playerShadow.transform.setToScaling(1f, 1f, 1f).setTranslation(0f, -0.04f, 1.1f);

        // Segmented road, rails, arches, light posts and speed particles:
        // every piece scrolls toward the camera and is placed on the track's
        // curve/slope each frame by updateScenery().
        for (int i = 0; i < 20; i++) {
            roadSegZ[i] = 13.5f - i * 4.2f;
            roadSegments.add(new ModelInstance(roadSegmentModel));
        }
        for (int i = 0; i < 16; i++) {
            railSegZ[i] = 13.5f - i * 4.5f;
            railSegments.add(new ModelInstance(railSegmentModel));
            railSegments.add(new ModelInstance(railSegmentModel));
        }
        for (int i = 0; i < 8; i++) {
            archZ[i] = 10f - i * 9f;
            archPillarsL.add(new ModelInstance(archPillarModel));
            archPillarsR.add(new ModelInstance(archPillarModel));
            archBeams.add(new ModelInstance(archBeamModel));
        }
        for (int i = 0; i < 12; i++) {
            postZ[i] = 6f - i * 7f;
            posts.add(new ModelInstance(postModel));
            postLamps.add(new ModelInstance(postLampModel));
        }
        for (int i = 0; i < 24; i++) {
            Particle p = new Particle();
            p.model = new ModelInstance(particleModel);
            p.z = 12f - i * 3.6f;
            p.baseX = (random.nextFloat() * 2f - 1f) * 6f;
            p.baseY = 0.4f + random.nextFloat() * 5f;
            particles.add(p);
        }
        // Explosion pool: 5 bursts x 6 parts, created once and reused, so
        // an explosion never allocates a ModelInstance mid-race.
        for (int i = 0; i < 5; i++) {
            Burst burst = new Burst();
            for (int j = 0; j < 6; j++) burst.parts.add(new BurstPart(new ModelInstance(burstModel)));
            burstPool.add(burst);
        }
        player = new ModelInstance(playerModel);
        cockpit = new ModelInstance(cockpitModel);
        nose = new ModelInstance(noseModel);
        leftWing = new ModelInstance(wingModel);
        rightWing = new ModelInstance(wingModel);
        leftEngine = new ModelInstance(engineModel);
        rightEngine = new ModelInstance(engineModel);
        leftLamp = new ModelInstance(lampModel);
        rightLamp = new ModelInstance(lampModel);

        // Detailed ground vehicles (1.7.0): one multi-part model per
        // vehicle, built from primitives. Per-instance material copies so
        // the garage colour (player) and the rival colours stay separate.
        kartModel = buildKartModel(b);
        compactModel = buildCompactModel(b);
        sportModel = buildSportModel(b);
        Model[] vehicleModels = {kartModel, compactModel, sportModel};
        for (int i = 0; i < 3; i++) {
            ModelInstance inst = new ModelInstance(vehicleModels[i]);
            for (int m = 0; m < inst.materials.size; m++)
                inst.materials.set(m, new Material(inst.materials.get(m)));
            vehicleInstances[i] = inst;
        }
        buildRivals();

        for (int i = 0; i < 18; i++) {
            addBuilding(-1, -72f + i * 4.7f);
            addBuilding(1, -69.5f + i * 4.7f);
        }
    }


    // ============================================================ 1.7.0 ====
    /** Procedural asphalt texture for the road segments: dark asphalt with
     *  faint noise, panel joints, a centre line and neon edge glow. The
     *  segments scroll toward the camera, so the texture stays fixed per
     *  segment and the road surface visibly moves. */
    private Texture makeRoadTexture() {
        Pixmap pm = new Pixmap(128, 256, Pixmap.Format.RGBA8888);
        pm.setColor(0.05f, 0.07f, 0.14f, 1f);
        pm.fill();
        for (int i = 0; i < 700; i++) {
            float v = 0.06f + random.nextFloat() * 0.05f;
            pm.setColor(v, v * 1.15f, v * 1.9f, 1f);
            pm.fillRectangle(random.nextInt(128), random.nextInt(256), 2, 2);
        }
        pm.setColor(0.10f, 0.13f, 0.22f, 1f);
        for (int y = 0; y < 256; y += 64) pm.fillRectangle(0, y, 128, 2);
        pm.setColor(0.05f, 0.75f, 0.85f, 1f);
        pm.fillRectangle(2, 0, 3, 256);
        pm.fillRectangle(123, 0, 3, 256);
        pm.setColor(0.16f, 0.22f, 0.38f, 1f);
        pm.fillRectangle(62, 0, 4, 256);
        // Lane dashes baked into the asphalt: they used to be 72 separate
        // models (one draw call each) floating above the road. The road is
        // 9.2 wide, so x = +/-1.05 maps to texture px 49 and 79; the dash
        // period (128 px) divides the 256 px texture, so it tiles cleanly
        // from one road segment to the next.
        pm.setColor(0.18f, 0.28f, 0.42f, 1f);
        for (int y = 0; y < 256; y += 128) {
            pm.fillRectangle(48, y, 3, 80);
            pm.fillRectangle(77, y, 3, 80);
        }
        Texture t = new Texture(pm);
        pm.dispose();
        return t;
    }

    /** One part of a multi-part model: creates the part on the current node. */
    private static MeshPartBuilder part(ModelBuilder b, String name, Material m) {
        return b.part(name, GL20.GL_TRIANGLES,
            VertexAttributes.Usage.Position | VertexAttributes.Usage.Normal, m);
    }

    /** Cylinder rotated/translated by a transform: MeshPartBuilder.cylinder
     *  has no Matrix4 overload, so the transform goes through
     *  setVertexTransform and is reset to identity right after. */
    private static void cylPart(ModelBuilder b, String name, Material m,
            float w, float h, float d, int div, Matrix4 t) {
        MeshPartBuilder mpb = part(b, name, m);
        mpb.setVertexTransform(t);
        mpb.cylinder(w, h, d, div);
        mpb.setVertexTransform(new Matrix4());
    }

    /** Adds a transformed cylinder to an existing mesh part (same
     *  material): used to merge all wheels, hubs or exhausts of a vehicle
     *  into one draw call instead of one mesh part per wheel. */
    private static void cylOnto(MeshPartBuilder mpb, float w, float h, float d, int div, Matrix4 t) {
        mpb.setVertexTransform(t);
        mpb.cylinder(w, h, d, div);
        mpb.setVertexTransform(new Matrix4());
    }

    /** Wheel transform: cylinder axis (Y) turned into an axle (X). */
    private static Matrix4 wheelTransform(float x, float y, float z) {
        return new Matrix4().setToTranslation(x, y, z).rotate(Vector3.Z, 90f);
    }

    /** Exhaust transform: cylinder axis (Y) turned into a tailpipe (Z). */
    private static Matrix4 pipeTransform(float x, float y, float z) {
        return new Matrix4().setToTranslation(x, y, z).rotate(Vector3.X, 90f);
    }

    /** An obstacle with a real face: dark body + neon bands top/bottom and
     *  two glowing front strips, so tall barriers stop looking like flat
     *  slabs of colour. One shared model, one instance per obstacle. */
    private Model buildTexturedObstacle(ModelBuilder b, float w, float h, float d, Color base, Color neon) {
        Material neonMat = new Material(ColorAttribute.createDiffuse(new Color(neon)),
            ColorAttribute.createEmissive(new Color(neon)));
        b.begin();
        b.node();
        part(b, "body", mat(base)).box(w, h, d);
        // All four neon strips share one material, so they are one mesh
        // part instead of four (5 draw calls per obstacle -> 2).
        MeshPartBuilder neonPart = part(b, "neon", neonMat);
        neonPart.box(0f, h * 0.5f - 0.09f, 0f, w + 0.06f, 0.18f, d + 0.06f);
        neonPart.box(0f, -h * 0.5f + 0.09f, 0f, w + 0.06f, 0.18f, d + 0.06f);
        neonPart.box(-w * 0.5f + 0.09f, 0f, d * 0.5f + 0.01f, 0.16f, h - 0.4f, 0.08f);
        neonPart.box(w * 0.5f - 0.09f, 0f, d * 0.5f + 0.01f, 0.16f, h - 0.4f, 0.08f);
        return b.end();
    }

    // ---- detailed vehicles (local space: front = -z, wheels touch y=-0.39)
    private Material glassMat() {
        return new Material(ColorAttribute.createDiffuse(new Color(0.08f, 0.22f, 0.48f, 1f)),
            ColorAttribute.createEmissive(new Color(0.03f, 0.1f, 0.25f, 1f)));
    }

    private Material tireMat() { return mat(new Color(0.05f, 0.05f, 0.08f, 1f)); }

    private Material hubMat() {
        return new Material(ColorAttribute.createDiffuse(new Color(0.75f, 0.78f, 0.85f, 1f)),
            ColorAttribute.createEmissive(new Color(0.12f, 0.13f, 0.16f, 1f)));
    }

    private Material darkMat() { return mat(new Color(0.08f, 0.09f, 0.13f, 1f)); }

    private Material headlightMat() {
        return new Material(ColorAttribute.createDiffuse(Color.WHITE),
            ColorAttribute.createEmissive(new Color(1f, 0.9f, 0.6f, 1f)));
    }

    private Material taillightMat() {
        return new Material(ColorAttribute.createDiffuse(new Color(0.8f, 0.05f, 0.1f, 1f)),
            ColorAttribute.createEmissive(new Color(1f, 0.1f, 0.15f, 1f)));
    }

    private Material neonMat() {
        return new Material(ColorAttribute.createDiffuse(new Color(0.2f, 0.95f, 1f, 1f)),
            ColorAttribute.createEmissive(new Color(0.2f, 0.95f, 1f, 1f)));
    }

    /** Kart Tucano: low open chassis, exposed wheels with hubcaps, seat,
     *  engine block, rear spoiler, headlights, underglow, twin exhausts. */
    private Model buildKartModel(ModelBuilder b) {
        // Parts are merged by material (body / dark / wheels / hubs /
        // headlights / taillights / underglow): 21 mesh parts -> 7, same
        // look, one draw call per material instead of per piece. The
        // "body" part stays first: tintVehicle() tints materials.get(0).
        Material body = mat(SKIN_COLORS[0]);
        b.begin(); b.node();
        MeshPartBuilder bodyPart = part(b, "body", body);
        bodyPart.box(0f, 0.08f, 0f, 1.5f, 0.32f, 1.9f);
        bodyPart.box(0f, 0.02f, -0.88f, 1.1f, 0.22f, 0.35f);
        bodyPart.box(0f, 0.48f, 1.02f, 1.35f, 0.06f, 0.28f);
        MeshPartBuilder darkPart = part(b, "dark", darkMat());
        darkPart.box(0f, 0.32f, 0.5f, 0.72f, 0.42f, 0.5f);
        darkPart.box(0f, 0.16f, 0.88f, 0.6f, 0.3f, 0.35f);
        darkPart.box(-0.45f, 0.32f, 1.02f, 0.06f, 0.28f, 0.06f);
        darkPart.box(0.45f, 0.32f, 1.02f, 0.06f, 0.28f, 0.06f);
        cylOnto(darkPart, 0.14f, 0.3f, 0.14f, 10, pipeTransform(-0.28f, 0.1f, 1.05f));
        cylOnto(darkPart, 0.14f, 0.3f, 0.14f, 10, pipeTransform(0.28f, 0.1f, 1.05f));
        MeshPartBuilder wheels = part(b, "wheels", tireMat());
        MeshPartBuilder hubs = part(b, "hubs", hubMat());
        for (float sx : new float[]{-0.68f, 0.68f}) {
            for (float sz : new float[]{-0.62f, 0.62f}) {
                cylOnto(wheels, 0.68f, 0.24f, 0.68f, 14, wheelTransform(sx, -0.05f, sz));
                cylOnto(hubs, 0.34f, 0.26f, 0.34f, 12, wheelTransform(sx * 1.03f, -0.05f, sz));
            }
        }
        MeshPartBuilder headlights = part(b, "headlights", headlightMat());
        headlights.box(-0.48f, 0.06f, -1.0f, 0.22f, 0.1f, 0.06f);
        headlights.box(0.48f, 0.06f, -1.0f, 0.22f, 0.1f, 0.06f);
        MeshPartBuilder taillights = part(b, "taillights", taillightMat());
        taillights.box(-0.48f, 0.14f, 1.0f, 0.22f, 0.1f, 0.06f);
        taillights.box(0.48f, 0.14f, 1.0f, 0.22f, 0.1f, 0.06f);
        part(b, "underglow", neonMat()).box(0f, -0.3f, 0f, 1.25f, 0.05f, 1.7f);
        return b.end();
    }

    /** Compacto Brisa 1.0: tall cabin with glass, roof, hood, grille,
     *  bumpers, mirrors, side skirts, wheels with hubcaps, underglow. */
    private Model buildCompactModel(ModelBuilder b) {
        // Parts merged by material: 27 mesh parts -> 8. "body" stays
        // first, so tintVehicle() still tints materials.get(0).
        Material body = mat(SKIN_COLORS[0]);
        b.begin(); b.node();
        MeshPartBuilder bodyPart = part(b, "body", body);
        bodyPart.box(0f, 0.02f, 0f, 1.5f, 0.55f, 2.0f);
        bodyPart.box(0f, 0.77f, 0.15f, 1.1f, 0.06f, 1.0f);
        bodyPart.box(0f, 0.22f, -0.72f, 1.3f, 0.14f, 0.5f);
        bodyPart.box(-0.8f, 0.38f, -0.25f, 0.1f, 0.12f, 0.18f);
        bodyPart.box(0.8f, 0.38f, -0.25f, 0.1f, 0.12f, 0.18f);
        part(b, "glass", glassMat()).box(0f, 0.5f, 0.15f, 1.15f, 0.5f, 1.05f);
        MeshPartBuilder darkPart = part(b, "dark", darkMat());
        darkPart.box(0f, 0.0f, -1.02f, 1.0f, 0.2f, 0.06f);
        darkPart.box(0f, -0.18f, -1.03f, 1.46f, 0.16f, 0.1f);
        darkPart.box(0f, -0.18f, 1.03f, 1.46f, 0.16f, 0.1f);
        darkPart.box(-0.76f, -0.14f, 0f, 0.06f, 0.14f, 1.6f);
        darkPart.box(0.76f, -0.14f, 0f, 0.06f, 0.14f, 1.6f);
        cylOnto(darkPart, 0.16f, 0.3f, 0.16f, 10, pipeTransform(0f, -0.08f, 1.06f));
        MeshPartBuilder wheels = part(b, "wheels", tireMat());
        MeshPartBuilder hubs = part(b, "hubs", hubMat());
        for (float sx : new float[]{-0.66f, 0.66f}) {
            for (float sz : new float[]{-0.62f, 0.62f}) {
                cylOnto(wheels, 0.64f, 0.22f, 0.64f, 14, wheelTransform(sx, -0.07f, sz));
                cylOnto(hubs, 0.32f, 0.24f, 0.32f, 12, wheelTransform(sx * 1.03f, -0.07f, sz));
            }
        }
        MeshPartBuilder headlights = part(b, "headlights", headlightMat());
        headlights.box(-0.5f, 0.08f, -1.02f, 0.24f, 0.12f, 0.06f);
        headlights.box(0.5f, 0.08f, -1.02f, 0.24f, 0.12f, 0.06f);
        MeshPartBuilder taillights = part(b, "taillights", taillightMat());
        taillights.box(-0.5f, 0.12f, 1.02f, 0.24f, 0.12f, 0.06f);
        taillights.box(0.5f, 0.12f, 1.02f, 0.24f, 0.12f, 0.06f);
        part(b, "underglow", neonMat()).box(0f, -0.32f, 0f, 1.25f, 0.05f, 1.8f);
        return b.end();
    }

    /** Esportivo Falcão GT: long low body, front splitter, sloped glass
     *  cabin, hood scoop, double rear spoiler, wide rear wheels, full-width
     *  light bars, side skirts, underglow, twin exhausts. */
    private Model buildSportModel(ModelBuilder b) {
        // Parts merged by material: 25 mesh parts -> 8. "body" stays
        // first, so tintVehicle() still tints materials.get(0).
        Material body = mat(SKIN_COLORS[0]);
        b.begin(); b.node();
        MeshPartBuilder bodyPart = part(b, "body", body);
        bodyPart.box(0f, -0.02f, 0f, 1.55f, 0.42f, 2.35f);
        bodyPart.box(0f, 0.57f, 0.3f, 1.0f, 0.06f, 1.0f);
        bodyPart.box(0f, 0.5f, 1.24f, 1.5f, 0.05f, 0.24f);
        bodyPart.box(0f, 0.36f, 1.24f, 1.5f, 0.05f, 0.24f);
        part(b, "glass", glassMat()).box(0f, 0.34f, 0.3f, 1.05f, 0.42f, 1.1f);
        MeshPartBuilder darkPart = part(b, "dark", darkMat());
        darkPart.box(0f, -0.18f, -1.22f, 1.5f, 0.08f, 0.32f);
        darkPart.box(0f, 0.22f, -0.7f, 0.5f, 0.1f, 0.45f);
        darkPart.box(-0.5f, 0.3f, 1.24f, 0.06f, 0.36f, 0.06f);
        darkPart.box(0.5f, 0.3f, 1.24f, 0.06f, 0.36f, 0.06f);
        darkPart.box(-0.78f, -0.14f, 0f, 0.06f, 0.14f, 1.9f);
        darkPart.box(0.78f, -0.14f, 0f, 0.06f, 0.14f, 1.9f);
        cylOnto(darkPart, 0.16f, 0.3f, 0.16f, 10, pipeTransform(-0.3f, -0.06f, 1.2f));
        cylOnto(darkPart, 0.16f, 0.3f, 0.16f, 10, pipeTransform(0.3f, -0.06f, 1.2f));
        MeshPartBuilder wheels = part(b, "wheels", tireMat());
        MeshPartBuilder hubs = part(b, "hubs", hubMat());
        for (float sx : new float[]{-0.68f, 0.68f}) {
            cylOnto(wheels, 0.66f, 0.24f, 0.66f, 14, wheelTransform(sx, -0.06f, -0.72f));
            cylOnto(hubs, 0.34f, 0.26f, 0.34f, 12, wheelTransform(sx * 1.03f, -0.06f, -0.72f));
            cylOnto(wheels, 0.72f, 0.26f, 0.72f, 14, wheelTransform(sx, -0.03f, 0.72f));
            cylOnto(hubs, 0.36f, 0.28f, 0.36f, 12, wheelTransform(sx * 1.03f, -0.03f, 0.72f));
        }
        part(b, "headlights", headlightMat()).box(0f, 0.06f, -1.19f, 1.3f, 0.1f, 0.06f);
        part(b, "taillights", taillightMat()).box(0f, 0.14f, 1.19f, 1.42f, 0.1f, 0.06f);
        part(b, "underglow", neonMat()).box(0f, -0.32f, 0f, 1.3f, 0.05f, 2.1f);
        return b.end();
    }

    /** The light strip rides on the building's front face, following the
     *  same curve and slope as the body. */
    private void placeBuildingLight(Building b) {
        float s = trackDist(b.z);
        b.light.transform.setToScaling(1f, b.height * 0.42f, 1f)
            .setTranslation(b.x + trackCenterX(s) - b.side * b.width * 0.25f,
                trackSlopeY(s) + b.height * 0.5f, b.z + b.depth * 0.51f);
    }

    /** Arches glow with the current district's neon colour. */
    private void setArchNeon(Color neon) {
        ColorAttribute e = (ColorAttribute) archPillarModel.materials.first().get(ColorAttribute.Emissive);
        if (e != null) e.color.set(neon);
        e = (ColorAttribute) archBeamModel.materials.first().get(ColorAttribute.Emissive);
        if (e != null) e.color.set(neon);
    }

    /** Three AI rival racers (Mario Kart-style, original fictional brands
     *  and colours only): a fast magenta kart, a steady gold compact and
     *  an irregular violet sports car. They race the same track, change
     *  lanes, dodge or hop over obstacles, and rubber-band gently toward
     *  the player so the race stays close. */
    private void buildRivals() {
        int[] types = {1, 2, 3};
        Color[] colors = {
            new Color(1f, 0.35f, 0.58f, 1f),   // magenta — Kart Tucano
            new Color(1f, 0.72f, 0.2f, 1f),    // gold — Compacto Brisa
            new Color(0.72f, 0.48f, 1f, 1f)    // violet — Esportivo Falcão
        };
        float[] speeds = {1.03f, 0.99f, 0.96f};
        Model[] models = {kartModel, compactModel, sportModel};
        for (int i = 0; i < 3; i++) {
            ModelInstance inst = new ModelInstance(models[i]);
            for (int m = 0; m < inst.materials.size; m++)
                inst.materials.set(m, new Material(inst.materials.get(m)));
            ColorAttribute diffuse = (ColorAttribute) inst.materials.get(0).get(ColorAttribute.Diffuse);
            if (diffuse != null) diffuse.color.set(colors[i]);
            ModelInstance shadow = new ModelInstance(shadowModel);
            Rival rival = new Rival(types[i], inst, shadow);
            rival.speedFactor = speeds[i];
            rival.wobblePhase = i * 2.1f;
            rivals.add(rival);
        }
    }

    private void resetRivals() {
        for (int i = 0; i < rivals.size; i++) {
            Rival r = rivals.get(i);
            r.s = worldScroll + 6f + i * 4f;
            r.lane = (i + 1) % 3;
            r.laneX = LANES[r.lane];
            r.laneTimer = 2f + random.nextFloat() * 2f;
            r.hopTimer = 0f; r.spinTimer = 0f; r.bumpTimer = 0f; r.spinAngle = 0f;
            r.z = 1.1f - (r.s - worldScroll);
        }
    }

    private void updateRivals(float delta) {
        for (Rival r : rivals) {
            float diff = r.s - worldScroll;
            float target = currentSpeed * r.speedFactor
                * (1f + 0.05f * (float)Math.sin(elapsed * 0.7f + r.wobblePhase));
            if (r.vehicleType == 3) target *= 1f + 0.06f * (float)Math.sin(elapsed * 1.7f + r.wobblePhase);
            if (diff < -8f) target *= 1.10f;       // rubber-band: catch up
            else if (diff > 14f) target *= 0.94f;  // rubber-band: ease off
            if (r.spinTimer > 0f) { target *= 0.3f; r.spinTimer -= delta; r.spinAngle += 900f * delta; }
            if (r.bumpTimer > 0f) { target *= 0.5f; r.bumpTimer -= delta; }
            r.s += target * delta;
            if (r.s < worldScroll - 16f) r.s = worldScroll - 16f;
            if (r.s > worldScroll + 30f) r.s = worldScroll + 30f;
            r.laneTimer -= delta;
            if (r.laneTimer <= 0f) {
                r.laneTimer = 2f + random.nextFloat() * 3f;
                if (random.nextFloat() < 0.6f) {
                    int dir = random.nextBoolean() ? 1 : -1;
                    r.lane = MathUtils.clamp(r.lane + dir, 0, 2);
                }
            }
            r.laneX = MathUtils.lerp(r.laneX, LANES[r.lane], Math.min(1f, delta * 6f));
            // Dodge or hop over obstacles ahead in the same lane; a hit
            // costs speed for a moment (visible stumble).
            r.hopTimer = Math.max(0f, r.hopTimer - delta);
            for (Obstacle o : obstacles) {
                float oz = o.body.transform.getTranslation(tmpV).z;
                float os = trackDist(oz);
                if (os < r.s + 1f || os > r.s + 11f) continue;
                boolean blocked = o.type == OBS_WALL ? r.lane != o.lane
                    : o.type == OBS_MOVER ? Math.abs(r.laneX - o.x) < 1.05f
                    : o.lane == r.lane;
                if (!blocked) continue;
                if (os - r.s > 5f && r.laneTimer > 1f) {
                    int away = r.lane == 0 ? 1 : r.lane == 2 ? -1 : (random.nextBoolean() ? 1 : -1);
                    r.lane = MathUtils.clamp(r.lane + away, 0, 2);
                    r.laneTimer = 1.5f;
                } else if (os - r.s < 4f && r.hopTimer <= 0f) {
                    r.hopTimer = 0.55f;
                }
                if (Math.abs(os - r.s) < 0.9f && r.hopTimer <= 0.05f && r.bumpTimer <= 0f) {
                    r.bumpTimer = 1f;
                    r.hopTimer = 0.4f;
                    r.s -= 1.5f;
                }
                break;
            }
            float hopY = r.hopTimer > 0f
                ? (float)Math.sin((0.55f - r.hopTimer) / 0.55f * Math.PI) * 0.9f : 0f;
            float weave = r.spinTimer > 0f
                ? (float)Math.sin(r.spinAngle * 0.035f) * 0.35f : 0f;
            r.z = 1.1f - (r.s - worldScroll);
            float worldX = r.laneX + weave + trackCenterX(r.s);
            float y = 0.42f + hopY + trackSlopeY(r.s);
            r.vehicle.transform.idt();
            if (r.spinTimer > 0f) {
                r.vehicle.transform.setTranslation(worldX, y, r.z).rotate(Vector3.Y, r.spinAngle);
            } else {
                r.vehicle.transform.setToTranslation(worldX, y, r.z);
            }
            float shadowScale = MathUtils.clamp(1f - hopY * 0.22f, 0.6f, 1f);
            r.shadow.transform.setToScaling(shadowScale, 1f, shadowScale)
                .setTranslation(worldX, -0.04f + trackSlopeY(r.s), r.z);
        }
    }

    /** Live race position (1st-4th), Mario Kart style: the player against
     *  the three rivals, ranked by distance travelled. */
    private int racePosition() {
        int pos = 1;
        for (Rival rival : rivals) if (rival.s > worldScroll) pos++;
        return pos;
    }

    // ---------------------------------------------------------- 1.7.0: tiro
    /** Fires a neon projectile forward along the track (Space / ATIRAR
     *  button). Short cooldown, no ammo. Projectiles follow the curve. */
    private void shoot() {
        if (state != State.PLAYING || shootCooldown > 0f) return;
        shootCooldown = 0.35f;
        // Reuse a projectile from the pool instead of allocating a new
        // ModelInstance on every shot.
        Projectile shot;
        if (projectilePool.size > 0) {
            shot = projectilePool.pop();
            shot.x = playerX; shot.y = 0.9f + playerY; shot.z = 0.2f;
        } else {
            shot = new Projectile(playerX, 0.9f + playerY, 0.2f, new ModelInstance(projectileModel));
        }
        shot.model.transform.setToTranslation(playerX + trackCenterX(worldScroll),
            0.9f + playerY + trackSlopeY(worldScroll), 0.2f);
        projectiles.add(shot);
    }

    private void updateProjectiles(float delta) {
        Iterator<Projectile> it = projectiles.iterator();
        while (it.hasNext()) {
            Projectile shot = it.next();
            shot.z -= 20f * delta;
            if (shot.z < -70f) { it.remove(); projectilePool.add(shot); continue; }
            float s = trackDist(shot.z);
            shot.model.transform.setToTranslation(shot.x + trackCenterX(s),
                shot.y + trackSlopeY(s), shot.z);
            boolean spent = false;
            for (Iterator<Obstacle> oit = obstacles.iterator(); oit.hasNext();) {
                Obstacle o = oit.next();
                float oz = o.body.transform.getTranslation(tmpV).z;
                float halfWidth = o.type == OBS_WALL ? 2.2f : 1.05f;
                if (Math.abs(shot.z - oz) < 1.1f && Math.abs(shot.x - o.x) < halfWidth) {
                    o.hp--;
                    spawnBurst(o.x, o.y + 1f, oz);
                    if (o.hp <= 0) { score += 25; oit.remove(); }
                    spent = true;
                    break;
                }
            }
            if (!spent) {
                for (Rival rival : rivals) {
                    if (rival.spinTimer > 0f) continue;
                    if (Math.abs(shot.z - rival.z) < 1.3f && Math.abs(shot.x - rival.laneX) < 1.15f) {
                        rival.spinTimer = 2f;
                        rival.spinAngle = 0f;
                        spawnBurst(rival.laneX, 1f, rival.z);
                        spent = true;
                        break;
                    }
                }
            }
            if (spent) { it.remove(); projectilePool.add(shot); }
        }
    }

    private void spawnBurst(float x, float y, float z) {
        if (bursts.size >= 5) return;
        // Reuse a burst from the pool (parts precreated in buildWorld);
        // in LEVE mode only 3 of the 6 parts fly, halving the cost.
        Burst burst = burstPool.size > 0 ? burstPool.pop() : new Burst();
        while (burst.parts.size < 6) burst.parts.add(new BurstPart(new ModelInstance(burstModel)));
        burst.life = 0.4f;
        burst.activeParts = graphicsLite ? 3 : 6;
        for (int i = 0; i < burst.activeParts; i++) {
            BurstPart part = burst.parts.get(i);
            float angle = random.nextFloat() * 6.283f;
            float up = random.nextFloat() * 2.2f + 0.6f;
            part.vel.set((float)Math.cos(angle) * 3.2f, up, (float)Math.sin(angle) * 3.2f);
            part.pos.set(x, y, z);
        }
        bursts.add(burst);
    }

    private void updateBursts(float delta) {
        Iterator<Burst> it = bursts.iterator();
        while (it.hasNext()) {
            Burst burst = it.next();
            burst.life -= delta;
            if (burst.life <= 0f) { it.remove(); burstPool.add(burst); continue; }
            float scale = Math.max(0.15f, burst.life / 0.4f);
            for (int pi = 0; pi < burst.activeParts; pi++) {
                BurstPart part = burst.parts.get(pi);
                part.pos.add(part.vel.x * delta, part.vel.y * delta, part.vel.z * delta);
                float s = trackDist(part.pos.z);
                part.model.transform.setToScaling(scale, scale, scale)
                    .setTranslation(part.pos.x + trackCenterX(s), part.pos.y + trackSlopeY(s), part.pos.z);
            }
        }
    }

    private Material mat(Color c) { return new Material(ColorAttribute.createDiffuse(new Color(c))); }

    private void loadImportedShip() {
        try {
            importedShipModel = new ObjLoader().loadModel(Gdx.files.internal("models/quaternius/spaceships/OBJ/Spaceship3.obj"));
            com.badlogic.gdx.math.collision.BoundingBox bounds = new com.badlogic.gdx.math.collision.BoundingBox();
            importedShipModel.calculateBoundingBox(bounds);
            Vector3 size = bounds.getDimensions(new Vector3());
            bounds.getCenter(shipCenter);
            shipScale = 1.72f / Math.max(size.x, Math.max(size.y, size.z));
            importedShip = new ModelInstance(importedShipModel);
            tintImportedShip();
        } catch (RuntimeException error) {
            Gdx.app.error("NeonDash", "Optional ship model could not be loaded; using the built-in ship", error);
            if (importedShipModel != null) { importedShipModel.dispose(); importedShipModel = null; }
            importedShip = null;
        }
    }

    /** The game logo is optional: if the image cannot be loaded, the menu
     *  falls back to the drawn title instead of crashing. */
    private void loadLogo() {
        try {
            logoTexture = new Texture(Gdx.files.internal("logo/neon-dash-logo.png"), true);
            logoTexture.setFilter(TextureFilter.MipMapLinearLinear, TextureFilter.Linear);
        } catch (RuntimeException error) {
            Gdx.app.error("NeonDash", "Logo could not be loaded; using the drawn title", error);
            if (logoTexture != null) { logoTexture.dispose(); logoTexture = null; }
        }
    }

    /** Display/UI fonts (Orbitron Bold for titles, Chakra Petch SemiBold for
     *  the interface — both OFL). The generated fonts include • (U+2022) and
     *  the pt-BR accents the default libGDX font lacks. Each font falls back
     *  independently to the default font when its TTF cannot be generated. */
    private void loadFonts() {
        try {
            titleFont = generateFont("fonts/orbitron-700.ttf", 64);
            titleScaleFactor = 15f / 64f;
        } catch (RuntimeException error) {
            Gdx.app.error("NeonDash", "Title font could not be loaded; using the default font", error);
            titleFont = null;
        }
        try {
            BitmapFont uiFont = generateFont("fonts/chakra-petch-600.ttf", 40);
            font.dispose();
            font = uiFont;
            font.getData().setScale(1.12f);
            fontScaleFactor = 15f / 40f;
        } catch (RuntimeException error) {
            Gdx.app.error("NeonDash", "UI font could not be loaded; using the default font", error);
        }
    }

    private BitmapFont generateFont(String path, int size) {
        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal(path));
        try {
            FreeTypeFontParameter params = new FreeTypeFontParameter();
            params.size = size;
            params.characters = FreeTypeFontGenerator.DEFAULT_CHARS + "•ÇçÃãÕõÉéÊêÍíÓóÔôÂâÀàÜü";
            params.minFilter = TextureFilter.Linear;
            params.magFilter = TextureFilter.Linear;
            return generator.generateFont(params);
        } finally {
            generator.dispose();
        }
    }

    /** Background music: original synthwave loops composed for the game
     *  ("Neon Dash Sound" — see ASSET_CREDITS.md). Both tracks are
     *  optional: if one fails to load, the game stays silent instead of
     *  crashing, like the other optional assets. */
    private void loadMusic() {
        try {
            menuMusic = Gdx.audio.newMusic(Gdx.files.internal("music/menu-synthwave.mp3"));
            menuMusic.setLooping(true);
            menuMusic.setVolume(0.5f);
        } catch (RuntimeException error) {
            Gdx.app.error("NeonDash", "Menu music could not be loaded; playing silent", error);
            menuMusic = null;
        }
        try {
            raceMusic = Gdx.audio.newMusic(Gdx.files.internal("music/race-synthwave.mp3"));
            raceMusic.setLooping(true);
            raceMusic.setVolume(0.5f);
        } catch (RuntimeException error) {
            Gdx.app.error("NeonDash", "Race music could not be loaded; playing silent", error);
            raceMusic = null;
        }
        musicMuted = Gdx.app.getPreferences("neon-dash").getBoolean("muted", false);
        updateMusic();
    }

    /** Menu music outside a run, race music while playing; nothing when muted. */
    private void updateMusic() {
        Music wanted = state == State.PLAYING ? raceMusic : menuMusic;
        Music other = state == State.PLAYING ? menuMusic : raceMusic;
        if (other != null && other.isPlaying()) other.stop();
        if (musicMuted) {
            if (wanted != null && wanted.isPlaying()) wanted.stop();
            return;
        }
        if (wanted != null && !wanted.isPlaying()) wanted.play();
    }

    private void toggleMute() {
        musicMuted = !musicMuted;
        Gdx.app.getPreferences("neon-dash").putBoolean("muted", musicMuted).flush();
        updateMusic();
    }

    /** Applies the selected garage color to the bodywork of every ground
     *  vehicle (the "body" part is materials.get(0) in each vehicle model).
     *  The ship keeps its own tint in tintImportedShip(). */
    private void tintVehicle() {
        Color skin = SKIN_COLORS[selectedSkin];
        for (ModelInstance inst : vehicleInstances) {
            if (inst == null) continue;
            ColorAttribute diffuse = (ColorAttribute) inst.materials.get(0).get(ColorAttribute.Diffuse);
            if (diffuse != null) diffuse.color.set(skin);
        }
    }

    private void tintImportedShip() {
        if (importedShipModel == null) return;
        Color base = SKIN_COLORS[selectedSkin];
        for (Material material : importedShipModel.materials) {
            ColorAttribute diffuse = (ColorAttribute) material.get(ColorAttribute.Diffuse);
            if (diffuse != null) diffuse.color.set(base);
        }
    }

    /** Loads the CC0 glTF models downloaded by scripts/fetch_game_assets.py.
     *  Falls back to the built-in primitives (per model) when a file cannot be loaded. */
    private void loadGltfModels() {
        buildingLargeModel = loadGltfModel("models/quaternius/city/Building_Large_2.gltf",
            buildingLargeMin, buildingLargeSize);
        buildingSmallModel = loadGltfModel("models/quaternius/city/Building_Small_1.gltf",
            buildingSmallMin, buildingSmallSize);
        buildingMediumModel = loadGltfModel("models/quaternius/city/Building_Medium_2.gltf",
            buildingMediumMin, buildingMediumSize);
        if (buildingMediumModel == null) {
            // Some pack listings name it Building_Medium_2_001 instead.
            buildingMediumModel = loadGltfModel("models/quaternius/city/Building_Medium_2_001.gltf",
                buildingMediumMin, buildingMediumSize);
        }
        crateModel = loadGltfModel("models/quaternius/scifi/Prop_Crate_Large.gltf", crateMin, crateSize);
    }

    private Model loadGltfModel(String path, Vector3 outMin, Vector3 outSize) {
        try {
            SceneAsset asset = new GLTFLoader().load(Gdx.files.internal(path));
            Model model = asset.scene.model;
            convertToStandardMaterials(model);
            BoundingBox bounds = new BoundingBox();
            model.calculateBoundingBox(bounds);
            bounds.getMin(outMin);
            outSize.set(bounds.getDimensions(new Vector3()));
            Gdx.app.log("NeonDash", "Loaded glTF model: " + path + " size=" + outSize);
            return model;
        } catch (RuntimeException error) {
            Gdx.app.error("NeonDash", "glTF model could not be loaded: " + path + "; using primitive fallback", error);
            outMin.set(UNIT_MIN);
            outSize.set(UNIT_SIZE);
            return null;
        }
    }

    /** gdx-gltf creates PBR materials, which the game's DefaultShader ignores
     *  (models would render white). Convert each material to the standard
     *  attributes the DefaultShader understands: diffuse texture + diffuse color. */
    private static void convertToStandardMaterials(Model model) {
        for (Material src : model.materials) {
            PBRColorAttribute baseColor = (PBRColorAttribute) src.get(PBRColorAttribute.BaseColorFactor);
            PBRTextureAttribute baseTex = (PBRTextureAttribute) src.get(PBRTextureAttribute.BaseColorTexture);
            ColorAttribute emissive = (ColorAttribute) src.get(ColorAttribute.Emissive);
            Array<Attribute> copy = new Array<Attribute>();
            for (Attribute attr : src) copy.add(attr);
            for (Attribute attr : copy) {
                if (attr.getClass().getName().startsWith("net.mgsx.gltf.")) src.remove(attr.type);
            }
            if (baseTex != null) src.set(TextureAttribute.createDiffuse(baseTex.textureDescription.texture));
            if (baseColor != null) src.set(ColorAttribute.createDiffuse(new Color(baseColor.color)));
            else if (baseTex == null) src.set(ColorAttribute.createDiffuse(Color.WHITE));
            if (emissive != null) src.set(ColorAttribute.createEmissive(new Color(emissive.color)));
        }
    }

    /** Building dimensions follow the current district's profile, so each
     *  district has its own skyline: low and wide in the industrial zone,
     *  tall and narrow in the vertical garden, and so on. */
    private void randomizeBuildingDims(Building b) {
        b.width = 1.4f + random.nextFloat() * ZONE_W_MAX[zone];
        b.height = ZONE_H_MIN[zone] + random.nextFloat() * (ZONE_H_MAX[zone] - ZONE_H_MIN[zone]);
        b.depth = 2.2f + random.nextFloat() * 3.8f;
        b.x = b.side * (6.2f + random.nextFloat() * 5f);
    }

    private void addBuilding(int side, float z) {
        int kind = 0;
        Model model = buildingModel;
        int[] kinds = new int[3];
        int available = 0;
        if (buildingLargeModel != null) kinds[available++] = 1;
        if (buildingSmallModel != null) kinds[available++] = 2;
        if (buildingMediumModel != null) kinds[available++] = 3;
        if (available > 0) {
            kind = kinds[random.nextInt(available)];
            model = kind == 1 ? buildingLargeModel : kind == 2 ? buildingSmallModel : buildingMediumModel;
        }
        ModelInstance body = new ModelInstance(model);
        // Per-instance material copies: tint and fog must not leak to other buildings.
        for (int i = 0; i < body.materials.size; i++) body.materials.set(i, new Material(body.materials.get(i)));
        float tint = 0.85f + random.nextFloat() * 0.15f;
        Color baseColor;
        if (kind == 0) {
            int colorIndex = random.nextInt(4);
            baseColor = new Color(0.075f + colorIndex * 0.014f, 0.10f + colorIndex * 0.018f,
                0.22f + colorIndex * 0.045f, 1f);
            baseColor.mul(tint);
        } else {
            baseColor = new Color(tint, tint, tint, 1f);
        }
        // Every material needs a diffuse color so tint/fog can be applied per frame.
        for (Material m : body.materials) {
            ColorAttribute diffuse = (ColorAttribute) m.get(ColorAttribute.Diffuse);
            if (diffuse == null) m.set(ColorAttribute.createDiffuse(new Color(baseColor)));
            else diffuse.color.set(baseColor);
        }
        ModelInstance light = new ModelInstance(buildingLightModel);
        // Per-instance light strip, tinted with the district's neon color.
        light.materials.set(0, new Material(light.materials.get(0)));
        ColorAttribute lightDiffuse = (ColorAttribute) light.materials.get(0).get(ColorAttribute.Diffuse);
        if (lightDiffuse != null) lightDiffuse.color.set(NEON[zone]);
        Building b = new Building(side, body, light, 0f, 0f, 0f, 0f);
        b.modelKind = kind;
        b.baseColor = baseColor;
        b.z = z;
        randomizeBuildingDims(b);
        placeBuilding(b, z);
        placeBuildingLight(b);
        applyBuildingFog(b, z);
        buildings.add(b);
    }

    /** Positions a building body from its stored dimensions, centering the
     *  model horizontally and resting its base at y = -0.12. Works for the
     *  unit box (min -0.5, size 1) and for glTF models (arbitrary bounds). */
    private void placeBuilding(Building b, float z) {
        Vector3 min, size;
        if (b.modelKind == 1) { min = buildingLargeMin; size = buildingLargeSize; }
        else if (b.modelKind == 2) { min = buildingSmallMin; size = buildingSmallSize; }
        else if (b.modelKind == 3) { min = buildingMediumMin; size = buildingMediumSize; }
        else { min = UNIT_MIN; size = UNIT_SIZE; }
        float sx = b.width / size.x, sy = b.height / size.y, sz = b.depth / size.z;
        float s = trackDist(z);
        float tx = b.x + trackCenterX(s) - (min.x + size.x * 0.5f) * sx;
        float ty = -0.12f + trackSlopeY(s) - min.y * sy;
        float tz = z - (min.z + size.z * 0.5f) * sz;
        b.body.transform.setToScaling(sx, sy, sz).setTranslation(tx, ty, tz);
    }

    /** Fake fog without a custom shader: fade the building's diffuse color
     *  toward the district sky color as it gets farther from the camera. */
    private void applyBuildingFog(Building b, float z) {
        float dist = 11.5f - z;
        float t = MathUtils.clamp((dist - 30f) / 45f, 0f, 1f) * 0.85f;
        fogScratch.set(b.baseColor).lerp(SKY[zone], t);
        for (Material m : b.body.materials) {
            ColorAttribute diffuse = (ColorAttribute) m.get(ColorAttribute.Diffuse);
            if (diffuse != null) diffuse.color.set(fogScratch);
        }
    }

    private void installInput() {
        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override public boolean keyDown(int keycode) {
                if (keycode == Input.Keys.M) { toggleMute(); return true; }
                if (state == State.SPLASH) { state = State.MENU; return true; }
                if (keycode == Input.Keys.ESCAPE || keycode == Input.Keys.BACK) {
                    if (state == State.PLAYING) state = State.PAUSED;
                    else if (state == State.PAUSED || state == State.GARAGE) state = State.MENU;
                    else state = State.MENU;
                    return true;
                }
                if (state == State.PLAYING) {
                    if (keycode == Input.Keys.LEFT || keycode == Input.Keys.A) moveLane(-1);
                    if (keycode == Input.Keys.RIGHT || keycode == Input.Keys.D) moveLane(1);
                    if (keycode == Input.Keys.UP || keycode == Input.Keys.W) jump();
                    if (keycode == Input.Keys.SPACE) shoot();
                }
                return true;
            }
            @Override public boolean touchDown(int x, int y, int pointer, int button) {
                touchStartX = x; touchStartY = y; return true;
            }
            @Override public boolean touchUp(int x, int y, int pointer, int button) {
                handleTouch(x, y); return true;
            }
        });
    }

    private void handleTouch(int x, int screenY) {
        float w = Gdx.graphics.getWidth(), h = Gdx.graphics.getHeight();
        float y = h - screenY;
        if (state == State.SPLASH) { state = State.MENU; return; }
        if (state == State.MENU) {
            if (inside(x, y, 18f, h - 82f, 210f, 64f)) { toggleGraphics(); return; }
            if (inside(x, y, w - 96f, h - 82f, 80f, 64f)) { toggleMute(); return; }
            if (inside(x, y, w * 0.2f, h * 0.31f, w * 0.6f, h * 0.105f)) startRun();
            else if (inside(x, y, w * 0.2f, h * 0.17f, w * 0.6f, h * 0.09f)) state = State.GARAGE;
            return;
        }
        if (state == State.GARAGE) {
            if (inside(x, y, w * 0.18f, h * 0.075f, w * 0.64f, h * 0.075f)) {
                state = State.MENU;
            } else if (inside(x, y, w * 0.10f, h * 0.70f, w * 0.38f, h * 0.05f)) {
                garageVehiclesTab = true;
            } else if (inside(x, y, w * 0.52f, h * 0.70f, w * 0.38f, h * 0.05f)) {
                garageVehiclesTab = false;
            } else {
                for (int i = 0; i < 4; i++) {
                    float cy = h * 0.66f - i * h * 0.112f;
                    float cardHeight = Math.min(h * 0.065f, 70f * uiScale(w));
                    if (inside(x, y, w * 0.10f, cy - cardHeight * 0.5f, w * 0.80f, cardHeight)) {
                        if (garageVehiclesTab) selectVehicle(i);
                        else selectSkin(i);
                        break;
                    }
                }
            }
            return;
        }
        if (state == State.PAUSED) {
            if (inside(x, y, w * 0.16f, h * 0.34f, w * 0.68f, h * 0.12f)) state = State.PLAYING;
            else if (inside(x, y, w * 0.16f, h * 0.19f, w * 0.68f, h * 0.11f)) startRun();
            else if (inside(x, y, w * 0.16f, h * 0.06f, w * 0.68f, h * 0.09f)) toggleGraphics();
            return;
        }
        if (state == State.GAME_OVER) {
            if (inside(x, y, w * 0.16f, h * 0.22f, w * 0.68f, h * 0.12f)) startRun();
            else if (inside(x, y, w * 0.16f, h * 0.075f, w * 0.68f, h * 0.10f)) state = State.MENU;
            return;
        }
        if (state == State.PLAYING) {
            if (inside(x, y, w - 96f, h - 82f, 80f, 64f)) { state = State.PAUSED; return; }
            if (inside(x, y, w - 176f, h - 82f, 80f, 64f)) { toggleMute(); return; }
            if (inside(x, y, w - 190f, 24f, 170f, 110f)) { shoot(); return; }
            int dx = x - touchStartX, dy = screenY - touchStartY;
            if (Math.abs(dx) > Math.abs(dy) && Math.abs(dx) > 34) moveLane(dx < 0 ? -1 : 1);
            else if (dy < -25 || (Math.abs(dx) < 30 && Math.abs(dy) < 30)) jump();
        }
    }

    private boolean inside(float x, float y, float bx, float by, float bw, float bh) {
        return x >= bx && x <= bx + bw && y >= by && y <= by + bh;
    }

    private void toggleGraphics() {
        graphicsLite = !graphicsLite;
        Gdx.app.getPreferences("neon-dash").putBoolean("graphics_lite", graphicsLite).flush();
    }

    private void loadProgress() {
        com.badlogic.gdx.Preferences p = Gdx.app.getPreferences("neon-dash");
        graphicsLite = p.getBoolean("graphics_lite", false);
        best = p.getInteger("best", 0);
        totalCoins = p.getInteger("coins", 0);
        selectedSkin = p.getInteger("skin", 0);
        for (int i = 0; i < unlockedSkins.length; i++) unlockedSkins[i] = p.getBoolean("skin_" + i, i == 0);
        if (selectedSkin < 0 || selectedSkin >= SKIN_COLORS.length || !unlockedSkins[selectedSkin]) selectedSkin = 0;
        selectedVehicle = p.getInteger("vehicle", 0);
        for (int i = 0; i < unlockedVehicles.length; i++) unlockedVehicles[i] = p.getBoolean("vehicle_" + i, i <= 1);
        if (selectedVehicle < 0 || selectedVehicle >= VEHICLE_NAMES.length || !unlockedVehicles[selectedVehicle]) selectedVehicle = 0;
    }

    private void selectSkin(int index) {
        int[] prices = {0, 60, 120, 200};
        com.badlogic.gdx.Preferences p = Gdx.app.getPreferences("neon-dash");
        if (!unlockedSkins[index]) {
            if (totalCoins < prices[index]) return;
            totalCoins -= prices[index];
            unlockedSkins[index] = true;
            p.putInteger("coins", totalCoins).putBoolean("skin_" + index, true).flush();
        }
        selectedSkin = index;
        p.putInteger("skin", selectedSkin).flush();
        playerModel.materials.first().set(ColorAttribute.createDiffuse(new Color(SKIN_COLORS[selectedSkin])));
        noseModel.materials.first().set(ColorAttribute.createDiffuse(new Color(SKIN_COLORS[selectedSkin])));
        tintImportedShip();
        tintVehicle();
    }

    /** Buys (with coins) or selects a garage vehicle, same flow as the colors. */
    private void selectVehicle(int index) {
        com.badlogic.gdx.Preferences p = Gdx.app.getPreferences("neon-dash");
        if (!unlockedVehicles[index]) {
            if (totalCoins < VEHICLE_PRICES[index]) return;
            totalCoins -= VEHICLE_PRICES[index];
            unlockedVehicles[index] = true;
            p.putInteger("coins", totalCoins).putBoolean("vehicle_" + index, true).flush();
        }
        selectedVehicle = index;
        p.putInteger("vehicle", selectedVehicle).flush();
        tintVehicle();
    }

    private void startRun() {
        obstacles.clear(); pickups.clear(); projectiles.clear(); bursts.clear();
        shootCooldown = 0f;
        finalPosition = 4;
        resetRivals();
        lane = 1; playerX = 0f; playerY = 0f; jumpTimer = 0f;
        spawnTimer = 0.7f; elapsed = 0f; score = 0; runCoins = 0; speed = 11.5f;
        shieldTimer = magnetTimer = doubleTimer = slowTimer = starTimer = 0f;
        currentSpeed = speed;
        zone = 0; shownZone = 0; districtBannerTimer = 2.6f; state = State.PLAYING;
        playerModel.materials.first().set(ColorAttribute.createDiffuse(new Color(SKIN_COLORS[selectedSkin])));
        noseModel.materials.first().set(ColorAttribute.createDiffuse(new Color(SKIN_COLORS[selectedSkin])));
    }

    private void moveLane(int direction) { lane = MathUtils.clamp(lane + direction, 0, 2); }
    private void jump() { if (jumpTimer <= 0.01f) jumpTimer = 0.68f; }

    @Override public void render() {
        frameCount++;
        float delta = Math.min(Gdx.graphics.getDeltaTime(), 0.05f);
        uiTime += delta;
        if (state == State.SPLASH) {
            splashTimer += delta;
            if (splashTimer >= 2f) state = State.MENU;
        }
        if (state == State.PLAYING) updateGame(delta);
        else updateScenery(delta * 0.22f);
        updatePlayer(delta);
        updateMusic();
        ScreenUtils.clear(SKY[zone], true);
        drawBackdrop();
        Gdx.gl.glClear(GL20.GL_DEPTH_BUFFER_BIT);
        Gdx.gl.glEnable(GL20.GL_DEPTH_TEST);
        camera.viewportWidth = Gdx.graphics.getWidth(); camera.viewportHeight = Gdx.graphics.getHeight();
        // Cinematic chase camera (1.7.0): low and close behind the vehicle,
        // FOV opens with speed, rolls on lane changes and banks into the
        // curves. The camera rides the track's centre and slope, so the
        // road ahead always bends where the camera looks.
        float cxNow = trackCenterX(worldScroll);
        float cxAhead = trackCenterX(worldScroll + 13f);
        float syAhead = trackSlopeY(worldScroll + 13f);
        camX = MathUtils.lerp(camX, playerX * 0.45f, Math.min(1f, delta * 5f));
        float targetFov = 70f + (speed - 11.5f) / 11.5f * 12f;
        camFov = MathUtils.lerp(camFov, targetFov, Math.min(1f, delta * 3f));
        camera.fieldOfView = camFov;
        float bank = MathUtils.clamp(-trackCurveSlope(worldScroll + 6f) * 0.9f, -0.10f, 0.10f);
        float roll = MathUtils.clamp((playerX - camX) * 0.06f, -0.06f, 0.06f) + bank;
        camera.up.set((float)Math.sin(roll), (float)Math.cos(roll), 0f);
        camera.position.set(cxNow + camX, 4.4f + trackSlopeY(worldScroll), 10.2f);
        camera.lookAt(cxAhead + camX * 0.4f, syAhead + 0.7f, -10f);
        camera.update();

        modelBatch.begin(camera);
        for (ModelInstance seg : roadSegments) modelBatch.render(seg, environment);
        for (ModelInstance rail : railSegments) modelBatch.render(rail, environment);
        // LEVE mode: half the buildings (every other pair, so both sides
        // stay even), no light strips, half the arches and posts, no speed
        // particles and no obstacle shadows — about 90 fewer draw calls.
        for (int bi = 0; bi < buildings.size; bi++) {
            if (graphicsLite && (bi / 2) % 2 == 1) continue;
            Building building = buildings.get(bi);
            modelBatch.render(building.body, environment);
            if (!graphicsLite) modelBatch.render(building.light, environment);
        }
        for (int i = 0; i < archBeams.size; i++) {
            if (graphicsLite && i >= 4) break;
            modelBatch.render(archPillarsL.get(i), environment);
            modelBatch.render(archPillarsR.get(i), environment);
            modelBatch.render(archBeams.get(i), environment);
        }
        for (int i = 0; i < posts.size; i++) {
            if (graphicsLite && i >= 6) break;
            modelBatch.render(posts.get(i), environment);
            modelBatch.render(postLamps.get(i), environment);
        }
        if (!graphicsLite) for (Particle p : particles) modelBatch.render(p.model, environment);
        if (state != State.GAME_OVER) {
            modelBatch.render(playerShadow, environment);
            if (selectedVehicle == 0) {
                if (importedShip != null) modelBatch.render(importedShip, environment);
                else {
                    modelBatch.render(player, environment); modelBatch.render(nose, environment); modelBatch.render(cockpit, environment);
                    modelBatch.render(leftWing, environment); modelBatch.render(rightWing, environment);
                    modelBatch.render(leftEngine, environment); modelBatch.render(rightEngine, environment);
                    modelBatch.render(leftLamp, environment); modelBatch.render(rightLamp, environment);
                }
            } else {
                modelBatch.render(vehicleInstances[selectedVehicle - 1], environment);
            }
        }
        if (state == State.PLAYING || state == State.PAUSED) {
            for (Rival rival : rivals) {
                if (rival.z < -60f || rival.z > 12f) continue;
                modelBatch.render(rival.shadow, environment);
                modelBatch.render(rival.vehicle, environment);
            }
        }
        if (!graphicsLite) for (Obstacle obstacle : obstacles) modelBatch.render(obstacle.shadow, environment);
        for (Obstacle obstacle : obstacles) modelBatch.render(obstacle.body, environment);
        for (Pickup pickup : pickups) modelBatch.render(pickup.model, environment);
        for (Projectile shot : projectiles) modelBatch.render(shot.model, environment);
        for (Burst burst : bursts) for (int pi = 0; pi < burst.activeParts; pi++) modelBatch.render(burst.parts.get(pi).model, environment);
        modelBatch.end();
        drawInterface();
    }

    private void updateGame(float delta) {
        elapsed += delta;
        zone = ((int)(elapsed / 24f)) % DISTRICTS.length;
        if (zone != shownZone) { shownZone = zone; districtBannerTimer = 2.6f; }
        districtBannerTimer = Math.max(0f, districtBannerTimer - delta);
        // The rail colour and arch neon only change with the district:
        // rebuilding the material every frame allocated a ColorAttribute
        // and a Color 60 times a second for nothing.
        if (zone != appliedZone) {
            appliedZone = zone;
            railSegmentModel.materials.first().set(ColorAttribute.createDiffuse(new Color(NEON[zone])));
            setArchNeon(NEON[zone]);
        }
        speed = Math.min(23f, 11.5f + elapsed * 0.11f + zone * 0.55f) * VEHICLE_SPEED[selectedVehicle];
        score = (int)(elapsed * (doubleTimer > 0 ? 20f : 10f));
        shieldTimer = Math.max(0f, shieldTimer - delta);
        magnetTimer = Math.max(0f, magnetTimer - delta);
        doubleTimer = Math.max(0f, doubleTimer - delta);
        slowTimer = Math.max(0f, slowTimer - delta);
        starTimer = Math.max(0f, starTimer - delta);
        // Slow motion halves the world speed while active; the ship keeps
        // its own controls, so the player gets room to react.
        currentSpeed = speed * (slowTimer > 0f ? 0.55f : 1f);
        updateScenery(delta * currentSpeed);

        spawnTimer -= delta;
        if (spawnTimer <= 0f) spawnWave();
        shootCooldown = Math.max(0f, shootCooldown - delta);
        moveObstacles(delta);
        movePickups(delta);
        updateProjectiles(delta);
        updateRivals(delta);
        updateBursts(delta);
    }

    private void updateScenery(float amount) {
        worldScroll += amount;
        for (int i = 0; i < roadSegments.size; i++) {
            roadSegZ[i] += amount;
            if (roadSegZ[i] > 14f) roadSegZ[i] -= 84f;
            float s = trackDist(roadSegZ[i]);
            roadSegments.get(i).transform.setToRotation(Vector3.Y,
                (float)Math.toDegrees(Math.atan(trackCurveSlope(s))))
                .setTranslation(trackCenterX(s), trackSlopeY(s) - 0.28f, roadSegZ[i]);
        }
        for (int i = 0; i < 16; i++) {
            railSegZ[i] += amount;
            if (railSegZ[i] > 14f) railSegZ[i] -= 72f;
            float s = trackDist(railSegZ[i]);
            float yaw = (float)Math.toDegrees(Math.atan(trackCurveSlope(s)));
            float cx = trackCenterX(s), sy = trackSlopeY(s);
            railSegments.get(2 * i).transform.setToRotation(Vector3.Y, yaw)
                .setTranslation(cx - 4.45f, sy - 0.02f, railSegZ[i]);
            railSegments.get(2 * i + 1).transform.setToRotation(Vector3.Y, yaw)
                .setTranslation(cx + 4.45f, sy - 0.02f, railSegZ[i]);
        }
        // Fake fog only needs a refresh every 3rd frame: a building moves
        // ~0.3 units per frame and the fog factor barely changes at that
        // rate, but the old code walked every material of all 36 buildings
        // 60 times a second.
        boolean updateFog = frameCount % 3 == 0;
        for (Building b : buildings) {
            // The body's transform z includes a centering offset for glTF
            // models, so the logical z is tracked on the building itself.
            b.z += amount;
            if (b.z > 17f) {
                b.z -= 84.6f;
                relocateBuilding(b);
            } else {
                placeBuilding(b, b.z);
                if (updateFog) applyBuildingFog(b, b.z);
                placeBuildingLight(b);
            }
        }
        for (int i = 0; i < 8; i++) {
            archZ[i] += amount;
            if (archZ[i] > 14f) archZ[i] -= 72f;
            float s = trackDist(archZ[i]);
            float cx = trackCenterX(s), sy = trackSlopeY(s);
            archPillarsL.get(i).transform.setToTranslation(cx - 4.7f, sy + 2.2f, archZ[i]);
            archPillarsR.get(i).transform.setToTranslation(cx + 4.7f, sy + 2.2f, archZ[i]);
            archBeams.get(i).transform.setToTranslation(cx, sy + 4.5f, archZ[i]);
        }
        for (int i = 0; i < 12; i++) {
            postZ[i] += amount;
            if (postZ[i] > 14f) postZ[i] -= 84f;
            float s = trackDist(postZ[i]);
            float cx = trackCenterX(s), sy = trackSlopeY(s);
            float side = (i % 2 == 0) ? -1f : 1f;
            posts.get(i).transform.setToTranslation(cx + side * 5.3f, sy + 1.7f, postZ[i]);
            postLamps.get(i).transform.setToTranslation(cx + side * 5.0f, sy + 3.3f, postZ[i]);
        }
        if (graphicsLite) return;
        for (Particle p : particles) {
            p.z += amount * 1.7f;
            if (p.z > 12f) {
                p.z -= 75f;
                p.baseX = (random.nextFloat() * 2f - 1f) * 6f;
                p.baseY = 0.4f + random.nextFloat() * 5f;
            }
            float s = trackDist(p.z);
            p.model.transform.setToTranslation(trackCenterX(s) + p.baseX,
                trackSlopeY(s) + p.baseY, p.z);
        }
    }

    private void relocateBuilding(Building b) {
        randomizeBuildingDims(b);
        // Per-instance color only: the shared building model is never touched,
        // so other buildings keep their own color.
        float tint = 0.85f + random.nextFloat() * 0.15f;
        if (b.modelKind == 0) {
            int colorIndex = random.nextInt(4);
            b.baseColor.set(0.075f + colorIndex * 0.014f, 0.10f + colorIndex * 0.018f,
                0.22f + colorIndex * 0.045f, 1f).mul(tint);
        } else {
            b.baseColor.set(tint, tint, tint, 1f);
        }
        // Recycled buildings adopt the current district's neon light color.
        ColorAttribute lightDiffuse = (ColorAttribute) b.light.materials.get(0).get(ColorAttribute.Diffuse);
        if (lightDiffuse != null) lightDiffuse.color.set(NEON[zone]);
        placeBuilding(b, b.z);
        applyBuildingFog(b, b.z);
        placeBuildingLight(b);
    }

    private void spawnWave() {
        int safeLane;
        float roll = random.nextFloat();
        if (roll < 0.18f && elapsed > 35f) {
            // Muralha: parede larga bloqueando duas faixas, uma livre.
            safeLane = random.nextInt(3);
            spawnWall(safeLane);
        } else if (roll < 0.36f && elapsed > 15f) {
            // Sentinela: barreira alta que desliza entre as faixas.
            spawnMover();
            safeLane = random.nextInt(3);
        } else if (roll < 0.58f && elapsed > 20f) {
            // Zigue-zague: tres caixas baixas em faixas alternadas.
            safeLane = spawnZigzag();
        } else {
            int blocked = random.nextInt(3);
            spawnSingle(blocked, -34f);
            if (elapsed > 30f && random.nextFloat() < 0.30f) {
                int blocked2 = (blocked + 1 + random.nextInt(2)) % 3;
                spawnSingle(blocked2, -34f);
                safeLane = 3 - blocked - blocked2;
            } else {
                safeLane = (blocked + 1 + random.nextInt(2)) % 3;
            }
        }
        for (int i = 0; i < 4; i++) addPickup(COIN, safeLane, -27f - i * 2.4f);
        if (random.nextFloat() < 0.17f) {
            int kind = random.nextInt(5) + 1;
            addPickup(kind, safeLane, -38f);
        }
        // Mario Kart-style item box: a floating glowing cube that grants a
        // random power. Rarer than the power spheres; both coexist.
        if (elapsed > 10f && random.nextFloat() < 0.22f) {
            addPickup(ITEM_BOX, (safeLane + 1 + random.nextInt(2)) % 3, -38f);
        }
        spawnTimer = Math.max(0.78f, 1.2f - elapsed * 0.0025f) + random.nextFloat() * 0.32f;
    }

    /** One blocked lane: a tall barrier (jump over it and you crash) or a
     *  low crate (jumpable). The free lanes get the coin line. */
    private void spawnSingle(int blocked, float z) {
        boolean tall = random.nextFloat() < 0.38f;
        ModelInstance body;
        float ox = LANES[blocked], oy;
        int type;
        if (tall) {
            type = OBS_TALL;
            body = new ModelInstance(tallObstacleModel);
            body.transform.setToTranslation(ox, 1.38f, z);
            oy = 1.38f;
        } else {
            type = OBS_LOW;
            if (crateModel != null) {
                body = new ModelInstance(crateModel);
                float sx = 1.35f / crateSize.x, sy = 0.82f / crateSize.y, sz = 0.95f / crateSize.z;
                ox = LANES[blocked] - (crateMin.x + crateSize.x * 0.5f) * sx;
                oy = 0.01f - crateMin.y * sy;
                float oz = z - (crateMin.z + crateSize.z * 0.5f) * sz;
                body.transform.setToScaling(sx, sy, sz).setTranslation(ox, oy, oz);
            } else {
                body = new ModelInstance(lowObstacleModel);
                body.transform.setToTranslation(ox, 0.42f, z);
                oy = 0.42f;
            }
        }
        ModelInstance shadow = new ModelInstance(shadowModel);
        shadow.transform.setToScaling(tall ? 0.8f : 0.9f, 1f, tall ? 0.6f : 0.65f)
            .setTranslation(LANES[blocked], -0.04f, z);
        obstacles.add(new Obstacle(type, blocked, body, !tall, ox, oy, shadow, LANES[blocked]));
    }

    /** A low crate at an arbitrary z, used by the zigzag pattern. */
    private void spawnLow(int blocked, float z) {
        ModelInstance body;
        float ox = LANES[blocked], oy;
        if (crateModel != null) {
            body = new ModelInstance(crateModel);
            float sx = 1.35f / crateSize.x, sy = 0.82f / crateSize.y, sz = 0.95f / crateSize.z;
            ox = LANES[blocked] - (crateMin.x + crateSize.x * 0.5f) * sx;
            oy = 0.01f - crateMin.y * sy;
            float oz = z - (crateMin.z + crateSize.z * 0.5f) * sz;
            body.transform.setToScaling(sx, sy, sz).setTranslation(ox, oy, oz);
        } else {
            body = new ModelInstance(lowObstacleModel);
            body.transform.setToTranslation(ox, 0.42f, z);
            oy = 0.42f;
        }
        ModelInstance shadow = new ModelInstance(shadowModel);
        shadow.transform.setToScaling(0.9f, 1f, 0.65f).setTranslation(LANES[blocked], -0.04f, z);
        obstacles.add(new Obstacle(OBS_LOW, blocked, body, true, ox, oy, shadow, LANES[blocked]));
    }

    /** Sentinela: a tall orange barrier that slides from lane to lane as it
     *  approaches. Dodge it by watching where it is, not by jumping. */
    private void spawnMover() {
        ModelInstance body = new ModelInstance(moverModel);
        body.transform.setToTranslation(0f, 1.38f, -34f);
        ModelInstance shadow = new ModelInstance(shadowModel);
        shadow.transform.setToScaling(0.8f, 1f, 0.6f).setTranslation(0f, -0.04f, -34f);
        Obstacle mover = new Obstacle(OBS_MOVER, 1, body, false, 0f, 1.38f, shadow, 0f);
        mover.phase = random.nextFloat() * 6.28f;
        obstacles.add(mover);
    }

    /** Muralha: a wide wall covering two lanes; only the free lane is safe.
     *  The obstacle's lane field stores the free lane. */
    private void spawnWall(int freeLane) {
        int first = (freeLane + 1) % 3, second = (freeLane + 2) % 3;
        float centerX = (LANES[first] + LANES[second]) * 0.5f;
        ModelInstance body = new ModelInstance(wallModel);
        body.transform.setToTranslation(centerX, 1.38f, -34f);
        ModelInstance shadow = new ModelInstance(shadowModel);
        shadow.transform.setToScaling(2.6f, 1f, 0.65f).setTranslation(centerX, -0.04f, -34f);
        Obstacle wall = new Obstacle(OBS_WALL, freeLane, body, false, centerX, 1.38f, shadow, centerX);
        wall.hp = 2;
        obstacles.add(wall);
    }

    /** Zigue-zague: three low crates on alternating lanes, 6.5 units apart.
     *  Returns a lane that is free at the first step, for the coin line. */
    private int spawnZigzag() {
        int first = random.nextInt(3);
        int second = (first + 1 + random.nextInt(2)) % 3;
        int third = 3 - first - second;
        spawnLow(first, -34f);
        spawnLow(second, -40.5f);
        spawnLow(third, -47f);
        return (first + 1 + random.nextInt(2)) % 3;
    }

    private void addPickup(int kind, int laneIndex, float z) {
        Model model = kind == COIN ? coinModel : kind == ITEM_BOX ? itemBoxModel
            : kind == SHIELD ? shieldModel : kind == MAGNET ? magnetModel
            : kind == DOUBLE_SCORE ? doubleModel : kind == SLOW ? slowModel : starModel;
        ModelInstance instance = new ModelInstance(model);
        instance.transform.setToTranslation(LANES[laneIndex], kind == COIN ? 0.95f : 1.25f, z);
        if (kind == COIN) instance.transform.rotate(Vector3.X, 90f);
        pickups.add(new Pickup(kind, laneIndex, instance));
    }

    private void moveObstacles(float delta) {
        Iterator<Obstacle> it = obstacles.iterator();
        while (it.hasNext()) {
            Obstacle o = it.next();
            Vector3 p = o.body.transform.getTranslation(tmpV);
            p.z += currentSpeed * delta;
            float s = trackDist(p.z);
            float cx = trackCenterX(s), sy = trackSlopeY(s);
            if (o.type == OBS_MOVER) {
                // The sentinel slides between lanes as it approaches.
                o.x = (float)Math.sin(elapsed * 1.9f + o.phase) * 2.1f;
                o.shadowX = o.x;
            }
            o.body.transform.setTranslation(o.x + cx, o.y + sy, p.z);
            o.shadow.transform.setTranslation(o.shadowX + cx, -0.04f + sy, p.z);
            if (p.z > 3.5f) { it.remove(); continue; }
            boolean hit;
            if (o.type == OBS_WALL) hit = lane != o.lane; // o.lane is the free lane
            else if (o.type == OBS_MOVER) hit = Math.abs(playerX - o.x) < 1.05f;
            else hit = o.lane == lane;
            if (Math.abs(p.z - 1.1f) < 0.78f && hit && !(o.jumpable && playerY > 0.88f)) {
                if (starTimer > 0f) { it.remove(); }
                else if (shieldTimer > 0f) { shieldTimer = 0f; it.remove(); }
                else { finishRun(); return; }
            }
        }
    }

    private void movePickups(float delta) {
        Iterator<Pickup> it = pickups.iterator();
        while (it.hasNext()) {
            Pickup p = it.next();
            Vector3 pos = p.model.transform.getTranslation(tmpV);
            pos.z += currentSpeed * delta;
            if (p.kind == COIN && magnetTimer > 0f && pos.z > -9f && Math.abs(p.lane - lane) <= 1) {
                p.x = MathUtils.lerp(p.x, playerX, delta * 5f);
            }
            float s = trackDist(pos.z);
            // p.x is lane-relative (the magnet lerps toward playerX, which
            // is also lane-relative); the curve offset is added at render.
            float baseY = p.kind == COIN ? 0.95f : 1.25f;
            if (p.kind == ITEM_BOX) baseY += (float)Math.sin(elapsed * 3f + p.spin) * 0.18f;
            p.model.transform.setToTranslation(p.x + trackCenterX(s), baseY + trackSlopeY(s), pos.z);
            // The transform was just reset, so the spin angle must accumulate
            // on the pickup itself — a fixed per-frame rotation never spins.
            p.spin += (p.kind == COIN ? 220f : 100f) * delta;
            if (p.kind == COIN) p.model.transform.rotate(Vector3.X, 90f).rotate(Vector3.Y, p.spin);
            else p.model.transform.rotate(Vector3.Y, p.spin);
            float reach = magnetTimer > 0f && p.kind == COIN ? 1.65f : 0.85f;
            boolean near = Math.abs(pos.z - 1.1f) < reach && Math.abs(p.x - playerX) < 0.85f;
            if (near && (p.kind == COIN || Math.abs(p.x - playerX) < 1f)) {
                collect(p.kind); it.remove();
            } else if (pos.z > 5f) it.remove();
        }
    }

    private void collect(int kind) {
        if (kind == ITEM_BOX) {
            // Item box: a random power from the ones already in the game.
            collect(SHIELD + random.nextInt(5));
            return;
        }
        if (kind == COIN) { runCoins++; score += 25; }
        if (kind == SHIELD) shieldTimer = 8f;
        if (kind == MAGNET) magnetTimer = 10f;
        if (kind == DOUBLE_SCORE) doubleTimer = 10f;
        if (kind == SLOW) slowTimer = 6f;
        if (kind == STAR) starTimer = 6f;
    }

    private void finishRun() {
        finalPosition = racePosition();
        state = State.GAME_OVER;
        totalCoins += runCoins;
        best = Math.max(best, score);
        com.badlogic.gdx.Preferences p = Gdx.app.getPreferences("neon-dash");
        p.putInteger("best", best).putInteger("coins", totalCoins).putInteger("skin", selectedSkin)
            .putInteger("vehicle", selectedVehicle).flush();
    }

    private void updatePlayer(float delta) {
        playerX = MathUtils.lerp(playerX, LANES[lane], Math.min(1f, delta * VEHICLE_LANE_SPEED[selectedVehicle]));
        if (jumpTimer > 0f) {
            jumpTimer = Math.max(0f, jumpTimer - delta);
            playerY = (float)Math.sin((0.68f - jumpTimer) / 0.68f * Math.PI) * 1.62f;
        } else playerY = 0f;
        float bob = state == State.PLAYING ? (float)Math.sin(elapsed * 9f) * 0.035f : 0f;
        // The player rides the track's curve and slope: worldX is the lane
        // position plus the track centre at the player's distance, so the
        // ship and its shadow always stay on the road.
        float worldX = playerX + trackCenterX(worldScroll);
        float y = 0.42f + playerY + bob + trackSlopeY(worldScroll);
        if (selectedVehicle == 0) {
            if (importedShip != null) {
                // Translate first, then scale and recenter: Matrix4.translate()
                // post-multiplies, so scaling before translating shrinks the
                // translation itself and the ship renders near the middle
                // lane while its shadow uses the true playerX.
                importedShip.transform.setToTranslation(worldX, y + 0.08f, 1.1f)
                    .scale(shipScale, shipScale, shipScale)
                    .translate(-shipCenter.x, -shipCenter.y, -shipCenter.z);
            }
            player.transform.setToTranslation(worldX, y, 1.1f);
            nose.transform.setToRotation(Vector3.X, -90f).setTranslation(worldX, y + 0.03f, 0.38f);
            cockpit.transform.setToTranslation(worldX, y + 0.25f, 1.08f);
            leftWing.transform.setToTranslation(worldX - 0.72f, y - 0.035f, 1.20f);
            rightWing.transform.setToTranslation(worldX + 0.72f, y - 0.035f, 1.20f);
            leftEngine.transform.setToRotation(Vector3.X, 90f).setTranslation(worldX - 0.48f, y - 0.02f, 1.32f);
            rightEngine.transform.setToRotation(Vector3.X, 90f).setTranslation(worldX + 0.48f, y - 0.02f, 1.32f);
            leftLamp.transform.setToTranslation(worldX - 0.28f, y + 0.14f, 0.17f);
            rightLamp.transform.setToTranslation(worldX + 0.28f, y + 0.14f, 0.17f);
        } else {
            vehicleInstances[selectedVehicle - 1].transform.setToTranslation(worldX, y, 1.1f);
        }
        // Fake shadow: shrinks and fades as the ship jumps.
        float shadowScale = MathUtils.clamp(1f - playerY * 0.22f, 0.6f, 1f);
        playerShadow.transform.setToScaling(shadowScale, 1f, shadowScale)
            .setTranslation(worldX, -0.04f + trackSlopeY(worldScroll), 1.1f);
        playerShadowBlending.opacity = 0.45f * shadowScale;
    }

    private void drawBackdrop() {
        float w = Gdx.graphics.getWidth(), h = Gdx.graphics.getHeight();
        float screenAspect = w / h;
        float imageAspect = (float)skylineTexture.getWidth() / skylineTexture.getHeight();
        float crop = Math.max(0f, (1f - screenAspect / imageAspect) * 0.5f);
        Color tint = ZONE_TINT[zone];
        Gdx.gl.glDisable(GL20.GL_DEPTH_TEST);
        uiBatch.begin();
        uiBatch.setColor(tint);
        uiBatch.draw(skylineTexture, 0, 0, w, h, crop, 0, 1f - 2f * crop, 1f);
        uiBatch.setColor(Color.WHITE);
        uiBatch.end();
    }

    private void drawInterface() {
        float w = Gdx.graphics.getWidth(), h = Gdx.graphics.getHeight();
        Gdx.gl.glDisable(GL20.GL_DEPTH_TEST);
        uiBatch.begin();
        if (state == State.SPLASH) {
            // Splash: the logo scales in with a fade over the living city.
            float p = MathUtils.clamp(splashTimer / 1.2f, 0f, 1f);
            float pulse = 1f + 0.02f * (float)Math.sin(splashTimer * 5f);
            float s = Math.min(w * 0.8f, h * 0.34f) * (0.8f + 0.2f * p) * pulse;
            float alpha = MathUtils.clamp(splashTimer / 0.6f, 0f, 1f);
            if (logoTexture != null) {
                uiBatch.setColor(1f, 1f, 1f, alpha);
                uiBatch.draw(logoTexture, (w - s) * 0.5f, (h - s) * 0.5f, s, s);
                uiBatch.setColor(Color.WHITE);
            } else {
                drawTitleCentered("NEON", w * 0.5f, h * 0.60f, colorScratch.set(0.22f, 1f, 0.86f, alpha), 2.2f, w);
                drawTitleCentered("DASH 3D", w * 0.5f, h * 0.54f, colorScratch2.set(1f, 1f, 1f, alpha), 1.6f, w);
            }
            if (splashTimer > 0.9f) {
                drawTextCentered("TOQUE PARA CONTINUAR", w * 0.5f, h * 0.22f,
                    colorScratch.set(0.72f, 0.84f, 1f, alpha), 0.8f, w);
            }
        } else if (state == State.PLAYING) {
            drawRect(18, h - 82, 184, 64, COL_PANEL);
            drawText("PONTOS  " + score, 32, h - 40, Color.WHITE, 1.1f);
            drawText("MOEDAS  " + runCoins, 32, h - 65, COL_GOLD, 0.9f);
            int position = racePosition();
            drawTitleCentered(position + "º", w * 0.5f, h - 42,
                position == 1 ? COL_GOLD : Color.WHITE, 1.5f, w);
            drawTextCentered("POSIÇÃO", w * 0.5f, h - 68, COL_DIM, 0.55f, w);
            drawRect(w - 82, h - 72, 64, 54, COL_BTN);
            drawText("II", w - 63, h - 36, Color.WHITE, 1.1f);
            drawRect(w - 162, h - 72, 64, 54, COL_BTN);
            drawTextCentered(musicMuted ? "MUDO" : "SOM", w - 130, h - 36, Color.WHITE, 0.62f, w);
            Color shootColor = shootCooldown <= 0f ? SHOOT_READY : SHOOT_COOL;
            drawRect(w - 190f, 24f, 170f, 110f, shootColor);
            drawTextCentered("ATIRAR", w - 105f, 24f + 110f * 0.58f, Color.WHITE, 0.95f, w);
            drawText(DISTRICTS[zone], 20, 38, COL_DISTRICT, 0.82f);
            if (shieldTimer > 0) drawText("ESCUDO " + (int)shieldTimer + "s", 20, 64, COL_SHIELD, 0.82f);
            if (magnetTimer > 0) drawText("IMA " + (int)magnetTimer + "s", 20, 88, COL_MAGNET, 0.82f);
            if (doubleTimer > 0) drawText("2X PONTOS", 20, 112, COL_DOUBLE, 0.82f);
            if (slowTimer > 0) drawText("CAM. LENTA " + (int)slowTimer + "s", 20, 136, COL_SLOW, 0.82f);
            if (starTimer > 0) drawText("ESTRELA " + (int)starTimer + "s", 20, 160, COL_STAR, 0.82f);
            if (districtBannerTimer > 0f) {
                float a = MathUtils.clamp(districtBannerTimer, 0f, 1f);
                drawTextCentered("DISTRITO", w * 0.5f, h * 0.66f, colorScratch.set(0.7f, 0.85f, 1f, a), 0.9f, w);
                drawTitleCentered(DISTRICTS[zone], w * 0.5f, h * 0.60f,
                    colorScratch2.set(NEON[zone].r, NEON[zone].g, NEON[zone].b, a), 1.6f, w);
            }
        } else if (state == State.MENU) {
            // Home screen: big logo on top, slogan, record highlight, and a
            // pulsing "tap to play" button. The garage button stays below.
            // The logo keeps a safe margin from the top edge (notch/cutout).
            if (logoTexture != null) {
                float top = h * 0.94f;
                float s = Math.min(w * 0.84f, h * 0.30f);
                uiBatch.draw(logoTexture, (w - s) * 0.5f, top - s, s, s);
            } else {
                drawTitle("NEON", w * 0.29f, h * 0.81f, COL_CYAN, 2.2f);
                drawTitle("DASH 3D", w * 0.29f, h * 0.74f, Color.WHITE, 1.6f);
            }
            drawRect(w - 96, h - 82, 80, 64, COL_BTN);
            drawTextCentered(musicMuted ? "MUDO" : "SOM", w - 56, h - 46, Color.WHITE, 0.62f, w);
            // Graphics mode toggle (top left of the menu).
            drawRect(18, h - 82, 210, 64, COL_BTN);
            drawTextCentered(graphicsLite ? "GRÁFICOS: LEVE" : "GRÁFICOS: NORMAL", 123, h - 46, Color.WHITE, 0.62f, w);
            drawTextCentered("DESVIE  •  COLETE  •  SOBREVIVA", w * 0.5f, h * 0.585f, NEON[zone], 0.92f, w);
            drawTextCentered("6 DISTRITOS  •  5 PODERES  •  GARAGEM", w * 0.5f, h * 0.545f, COL_DIM, 0.78f, w);
            drawRect(w * 0.25f, h * 0.47f, w * 0.5f, h * 0.045f, COL_PANEL);
            drawTextCentered("RECORDE  " + best, w * 0.5f, h * 0.50f, COL_GOLD, 0.95f, w);
            float glow = 0.16f + 0.12f * (0.5f + 0.5f * (float)Math.sin(uiTime * 5f));
            drawRect(w * 0.2f - 8f, h * 0.31f - 8f, w * 0.6f + 16f, h * 0.105f + 16f,
                colorScratch.set(NEON[zone].r, NEON[zone].g, NEON[zone].b, glow));
            drawButton("TOQUE PARA JOGAR", w * 0.2f, h * 0.31f, w * 0.6f, h * 0.105f, NEON[zone]);
            drawButton("GARAGEM  •  " + totalCoins + " MOEDAS", w * 0.2f, h * 0.17f, w * 0.6f, h * 0.09f, COL_PURPLE);
            drawTextCentered("Desenvolvido por Loba", w * 0.5f, h * 0.06f, COL_DEV, 0.62f, w);
        } else if (state == State.GARAGE) {
            drawRect(w * 0.07f, h * 0.78f, w * 0.86f, h * 0.14f, COL_HEADER);
            drawRect(w * 0.07f, h * 0.78f, 5f * uiScale(w), h * 0.14f, NEON[zone]);
            drawTitleCentered("GARAGEM", w * 0.5f, h * 0.865f, Color.WHITE, 1.65f, w);
            drawTextCentered(garageVehiclesTab ? "ESCOLHA SEU VEÍCULO  •  " + totalCoins + " MOEDAS"
                    : "ESCOLHA SEU HOVER  •  " + totalCoins + " MOEDAS", w * 0.5f, h * 0.805f,
                COL_GOLD, 0.82f, w);
            // VEÍCULOS | CORES tabs between the header and the cards.
            drawRect(w * 0.10f, h * 0.70f, w * 0.38f, h * 0.05f,
                garageVehiclesTab ? COL_TAB_ON : COL_TAB_OFF);
            drawRect(w * 0.52f, h * 0.70f, w * 0.38f, h * 0.05f,
                garageVehiclesTab ? COL_TAB_OFF : COL_TAB_ON);
            drawTextCentered("VEÍCULOS", w * 0.29f, h * 0.725f, Color.WHITE, 0.9f, w);
            drawTextCentered("CORES", w * 0.71f, h * 0.725f, Color.WHITE, 0.9f, w);
            for (int i = 0; i < 4; i++) {
                float cy = h * 0.66f - i * h * 0.112f;
                float cardX = w * 0.10f, cardW = w * 0.80f;
                float cardH = Math.min(h * 0.065f, 70f * uiScale(w));
                float cardY = cy - cardH * 0.5f;
                drawRect(cardX, cardY, cardW, cardH, COL_CARD);
                boolean selected = garageVehiclesTab ? selectedVehicle == i : selectedSkin == i;
                if (selected) {
                    float border = 4f * uiScale(w);
                    drawRect(cardX, cardY, border, cardH, NEON[zone]);
                    drawRect(cardX + border, cardY, cardW - border, 2f * uiScale(w),
                        colorScratch.set(NEON[zone].r, NEON[zone].g, NEON[zone].b, 0.46f));
                }
                String status;
                if (garageVehiclesTab) {
                    drawText(VEHICLE_NAMES[i] + "  •  " + VEHICLE_BRANDS[i], cardX + cardW * 0.065f,
                        cy + 5f * uiScale(w), Color.WHITE, 0.87f);
                    status = selectedVehicle == i ? "EQUIPADO" : unlockedVehicles[i] ? "USAR" : VEHICLE_PRICES[i] + " MOEDAS";
                } else {
                    float swatch = Math.min(cardH * 0.44f, 25f * uiScale(w));
                    drawRect(cardX + cardW * 0.065f, cy - swatch * 0.5f, swatch, swatch, SKIN_COLORS[i]);
                    drawText(SKIN_NAMES[i], cardX + cardW * 0.17f, cy + 5f * uiScale(w), Color.WHITE, 0.87f);
                    status = selectedSkin == i ? "EQUIPADO" : unlockedSkins[i] ? "USAR" : SKIN_PRICES[i] + " MOEDAS";
                }
                drawTextRight(status, cardX + cardW * 0.94f, cy + 5f * uiScale(w),
                    selected ? NEON[zone] : COL_STATUS, 0.72f, w);
            }
            drawButton("VOLTAR", w * 0.18f, h * 0.075f, w * 0.64f, h * 0.075f, NEON[zone], w);
            drawTextCentered("PODERES: ESCUDO  •  IMA  •  2X  •  CAM. LENTA  •  ESTRELA",
                w * 0.5f, h * 0.20f, COL_DIM, 0.7f, w);
        } else {
            drawRect(w * 0.10f, h * 0.43f, w * 0.80f, h * 0.37f, COL_DARK_PANEL);
            if (state == State.PAUSED) {
                drawTitle("PAUSADO", w * 0.3f, h * 0.72f, Color.WHITE, 1.8f);
                drawButton("CONTINUAR", w * 0.16f, h * 0.34f, w * 0.68f, h * 0.12f, NEON[zone]);
                drawButton("RECOMEÇAR", w * 0.16f, h * 0.19f, w * 0.68f, h * 0.11f, COL_PURPLE);
                drawButton(graphicsLite ? "GRÁFICOS: LEVE" : "GRÁFICOS: NORMAL",
                    w * 0.16f, h * 0.06f, w * 0.68f, h * 0.09f, COL_PURPLE);
            } else {
                drawTitle("FIM DE JOGO", w * 0.22f, h * 0.73f, COL_PINK, 1.65f);
                drawText("VOCÊ FICOU EM " + finalPosition + "º LUGAR", w * 0.16f, h * 0.69f,
                    finalPosition == 1 ? COL_GOLD : Color.WHITE, 0.92f);
                drawText("PONTOS " + score + "     RECORDE " + best, w * 0.16f, h * 0.65f, Color.WHITE, 0.92f);
                drawText("+" + runCoins + " MOEDAS", w * 0.34f, h * 0.57f, COL_GOLD, 1.05f);
                drawButton("JOGAR DE NOVO", w * 0.16f, h * 0.22f, w * 0.68f, h * 0.12f, NEON[zone]);
                drawButton("MENU", w * 0.16f, h * 0.075f, w * 0.68f, h * 0.10f, COL_PURPLE);
            }
        }
        uiBatch.end();
        Gdx.gl.glEnable(GL20.GL_DEPTH_TEST);
    }

    private void drawRect(float x, float y, float width, float height, Color color) {
        uiBatch.setColor(color); uiBatch.draw(pixel, x, y, width, height); uiBatch.setColor(Color.WHITE);
    }

    private void drawButton(String label, float x, float y, float width, float height, Color color) {
        drawButton(label, x, y, width, height, color, Gdx.graphics.getWidth());
    }

    private void drawButton(String label, float x, float y, float width, float height, Color color, float screenWidth) {
        drawRect(x, y, width, height, colorScratch.set(color.r, color.g, color.b, 1.0f));
        drawTextCentered(label, x + width * 0.5f, y + height * 0.58f, Color.WHITE, 0.94f, screenWidth);
    }

    private void drawText(String text, float x, float y, Color color, float scale) {
        font.getData().setScale(scale * uiScale(Gdx.graphics.getWidth()) * fontScaleFactor);
        font.setColor(color);
        font.draw(uiBatch, text, x, y);
        font.getData().setScale(fontScaleFactor);
        font.setColor(Color.WHITE);
    }

    private void drawTextCentered(String text, float centerX, float y, Color color, float scale, float screenWidth) {
        font.getData().setScale(scale * uiScale(screenWidth) * fontScaleFactor);
        font.setColor(color);
        layoutScratch.setText(font, text);
        font.draw(uiBatch, layoutScratch, centerX - layoutScratch.width * 0.5f, y);
        font.getData().setScale(fontScaleFactor);
        font.setColor(Color.WHITE);
    }

    private void drawTextRight(String text, float rightX, float y, Color color, float scale, float screenWidth) {
        font.getData().setScale(scale * uiScale(screenWidth) * fontScaleFactor);
        font.setColor(color);
        layoutScratch.setText(font, text);
        font.draw(uiBatch, layoutScratch, rightX - layoutScratch.width, y);
        font.getData().setScale(fontScaleFactor);
        font.setColor(Color.WHITE);
    }

    /** Big display text in the Orbitron title font (falls back to the UI
     *  font when the title font could not be generated). */
    private void drawTitle(String text, float x, float y, Color color, float scale) {
        if (titleFont != null) {
            titleFont.getData().setScale(scale * uiScale(Gdx.graphics.getWidth()) * titleScaleFactor);
            titleFont.setColor(color);
            titleFont.draw(uiBatch, text, x, y);
            titleFont.getData().setScale(titleScaleFactor);
            titleFont.setColor(Color.WHITE);
        } else drawText(text, x, y, color, scale);
    }

    private void drawTitleCentered(String text, float centerX, float y, Color color, float scale, float screenWidth) {
        if (titleFont != null) {
            titleFont.getData().setScale(scale * uiScale(screenWidth) * titleScaleFactor);
            titleFont.setColor(color);
            layoutScratch.setText(titleFont, text);
            titleFont.draw(uiBatch, layoutScratch, centerX - layoutScratch.width * 0.5f, y);
            titleFont.getData().setScale(titleScaleFactor);
            titleFont.setColor(Color.WHITE);
        } else drawTextCentered(text, centerX, y, color, scale, screenWidth);
    }

    private float uiScale(float screenWidth) { return MathUtils.clamp(screenWidth / 400f, 0.72f, 2.0f); }

    @Override public void resize(int width, int height) {
        if (camera != null) { camera.viewportWidth = width; camera.viewportHeight = height; camera.update(); }
    }
    @Override public void pause() { if (state == State.PLAYING) state = State.PAUSED; }
    @Override public void resume() { }

    @Override public void dispose() {
        if (modelBatch != null) modelBatch.dispose();
        if (uiBatch != null) uiBatch.dispose();
        if (font != null) font.dispose();
        if (titleFont != null) titleFont.dispose();
        if (menuMusic != null) menuMusic.dispose();
        if (raceMusic != null) raceMusic.dispose();
        if (pixel != null) pixel.dispose();
        if (skylineTexture != null) skylineTexture.dispose();
        if (logoTexture != null) logoTexture.dispose();
        if (roadSegmentModel != null) roadSegmentModel.dispose();
        if (railSegmentModel != null) railSegmentModel.dispose();
        if (archPillarModel != null) archPillarModel.dispose();
        if (archBeamModel != null) archBeamModel.dispose();
        if (postModel != null) postModel.dispose();
        if (postLampModel != null) postLampModel.dispose();
        if (particleModel != null) particleModel.dispose();
        if (projectileModel != null) projectileModel.dispose();
        if (burstModel != null) burstModel.dispose();
        if (itemBoxModel != null) itemBoxModel.dispose();
        if (roadTexture != null) roadTexture.dispose();
        if (playerModel != null) playerModel.dispose();
        if (cockpitModel != null) cockpitModel.dispose();
        if (wingModel != null) wingModel.dispose();
        if (noseModel != null) noseModel.dispose();
        if (engineModel != null) engineModel.dispose();
        if (lampModel != null) lampModel.dispose();
        if (lowObstacleModel != null) lowObstacleModel.dispose();
        if (tallObstacleModel != null) tallObstacleModel.dispose();
        if (coinModel != null) coinModel.dispose();
        if (shieldModel != null) shieldModel.dispose();
        if (magnetModel != null) magnetModel.dispose();
        if (doubleModel != null) doubleModel.dispose();
        if (slowModel != null) slowModel.dispose();
        if (starModel != null) starModel.dispose();
        if (moverModel != null) moverModel.dispose();
        if (wallModel != null) wallModel.dispose();
        if (buildingModel != null) buildingModel.dispose();
        if (buildingLightModel != null) buildingLightModel.dispose();
        if (buildingLargeModel != null) buildingLargeModel.dispose();
        if (buildingSmallModel != null) buildingSmallModel.dispose();
        if (buildingMediumModel != null) buildingMediumModel.dispose();
        if (kartModel != null) kartModel.dispose();
        if (compactModel != null) compactModel.dispose();
        if (sportModel != null) sportModel.dispose();
        if (crateModel != null) crateModel.dispose();
        if (shadowModel != null) shadowModel.dispose();
        if (importedShipModel != null) importedShipModel.dispose();
    }

    private static final class Obstacle {
        final int type, lane; final ModelInstance body; final boolean jumpable;
        float x, y, shadowX, phase; int hp = 1; final ModelInstance shadow;
        // lane: blocked lane for LOW/TALL, center lane (1) for MOVER,
        // free lane for WALL. shadowX: where the fake shadow sits.
        Obstacle(int type, int lane, ModelInstance body, boolean jumpable, float x, float y,
                ModelInstance shadow, float shadowX) {
            this.type = type; this.lane = lane; this.body = body; this.jumpable = jumpable;
            this.x = x; this.y = y; this.shadow = shadow; this.shadowX = shadowX;
        }
    }
    private static final class Pickup {
        final int kind, lane; final ModelInstance model; float spin, x;
        Pickup(int kind, int lane, ModelInstance model) {
            this.kind = kind; this.lane = lane; this.model = model; this.x = LANES[lane];
        }
    }
    /** A neon projectile fired by the player: x is lane-relative, so it
     *  follows the track's curve like everything else. */
    private static final class Projectile {
        float x, y, z; final ModelInstance model;
        Projectile(float x, float y, float z, ModelInstance model) {
            this.x = x; this.y = y; this.z = z; this.model = model;
        }
    }
    private static final class BurstPart {
        final ModelInstance model; final Vector3 vel = new Vector3(); final Vector3 pos = new Vector3();
        BurstPart(ModelInstance model) { this.model = model; }
    }
    private static final class Burst {
        final Array<BurstPart> parts = new Array<>();
        float life;
        /** Parts actually drawn this burst (6 normally, 3 in LEVE mode). */
        int activeParts = 6;
    }
    /** A speed-line particle: baseX/baseY are offsets from the track
     *  centre, z scrolls faster than the world. */
    private static final class Particle {
        ModelInstance model;
        float baseX, baseY, z;
    }
    /** An AI rival racer: s is its distance travelled (the player's own s
     *  is worldScroll), laneX is its lane-relative x, z is its world z. */
    private static final class Rival {
        final int vehicleType; // 1 = kart, 2 = compact, 3 = sport
        final ModelInstance vehicle, shadow;
        float s, laneX, speedFactor, wobblePhase, laneTimer, hopTimer;
        float spinTimer, bumpTimer, spinAngle, z;
        int lane;
        Rival(int vehicleType, ModelInstance vehicle, ModelInstance shadow) {
            this.vehicleType = vehicleType; this.vehicle = vehicle; this.shadow = shadow;
        }
    }
    private static final class Building {
        final int side; final ModelInstance body, light;
        float width, height, depth, x, z;
        int modelKind;
        Color baseColor;
        Building(int side, ModelInstance body, ModelInstance light, float width, float height, float depth, float x) {
            this.side = side; this.body = body; this.light = light; this.width = width; this.height = height; this.depth = depth; this.x = x;
        }
    }
}
