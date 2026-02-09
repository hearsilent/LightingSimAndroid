precision highp float;

varying vec2 v_Position;

uniform vec2 u_resolution;
uniform float u_intensity;
uniform float u_disperse;
uniform float u_rotation;
uniform float u_radius;

// Distance to a line segment
// Returns vec2(distance, t parameter 0..1)
vec2 sdSegmentSim(vec2 p, vec2 a, vec2 b) {
    vec2 pa = p - a;
    vec2 ba = b - a;
    float h = clamp(dot(pa, ba) / dot(ba, ba), 0.0, 1.0);
    return vec2(length(pa - ba * h), h);
}

void main() {
    vec2 position = v_Position * u_resolution;

    // Light source at bottom (GL coordinates: Y=0 is bottom)
    vec2 sourceUV = vec2(0.5, 0.1);
    vec2 sourcePos = sourceUV * u_resolution;

    // Direction based on rotation
    // Base direction is Down (PI/2)
    float baseAngle = 3.14159265 / 2.0;
    float angle = baseAngle + u_rotation;
    vec2 dir = vec2(cos(angle), sin(angle));

    // Beam Geometry
    float beamLen = length(u_resolution);
    vec2 endPos = sourcePos + dir * beamLen;

    // Calculate SDF to the central axis
    vec2 segment = sdSegmentSim(position, sourcePos, endPos);
    float distToAxis = segment.x;
    float t = segment.y;

    float w0 = u_radius;

    float spreadFactor = 2.0 * u_disperse;

    float distAlongAxis = t * beamLen;

    // smoothstep(0.0, 0.2, t)
    float t_mapped = t / 0.2;
    float clamped_t_mapped = clamp(t_mapped, 0.0, 1.0);
    float startSmoothing = clamped_t_mapped * clamped_t_mapped * (3.0 - 2.0 * clamped_t_mapped);

    float currentWidth = w0 + distAlongAxis * spreadFactor * startSmoothing;

    // CA Functions
    float clampedDisperse = min(u_disperse, 0.78) / 0.78;
    float offsetAmt = 200.0 * clampedDisperse * t;

    // Perpendicular vector (swap and negate one component)
    // Negate X to match correct orientation in our coordinate system
    vec2 perp = vec2(dir.y, -dir.x);

    // Red channel
    vec2 posR = position + perp * offsetAmt;
    float distR = sdSegmentSim(posR, sourcePos, endPos).x;
    float beamR = 1.0 - smoothstep(0.0, currentWidth, distR);
    beamR = pow(beamR, 1.2);

    // Green channel
    float distG = distToAxis;
    float beamG = 1.0 - smoothstep(0.0, currentWidth, distG);
    beamG = pow(beamG, 1.2);

    // Blue channel
    vec2 posB = position - perp * offsetAmt;
    float distB = sdSegmentSim(posB, sourcePos, endPos).x;
    float beamB = 1.0 - smoothstep(0.0, currentWidth, distB);
    beamB = pow(beamB, 1.2);

    float density = w0 / currentWidth;
    float flux = density * density * 1.2; // Boost flux for brighter beam
    float distFromSource = length(position - sourcePos);
    float falloff = 1.0 / (1.0 + distFromSource * 0.003); // Reduced from 0.005 for less falloff

    // Halo
    vec3 lightColor = vec3(beamR, beamG, beamB);

    float outerSpreadFactor = spreadFactor * 8.0;
    float outerWidth = w0 + distAlongAxis * outerSpreadFactor * startSmoothing;
    float outerBeam = 1.0 - smoothstep(0.0, outerWidth, distG);
    outerBeam = pow(outerBeam, 3.5);

    float outerIntensity = 0.05 * u_intensity * falloff;

    vec3 mainBeamColor = lightColor * u_intensity * flux * falloff;
    vec3 outerBeamColor = vec3(outerBeam) * outerIntensity;

    vec3 combinedLight = mainBeamColor + outerBeamColor;

    // Background is black
    vec3 color = vec3(0.0) + combinedLight;

    // ACES tone mapping
    const float a = 2.51;
    const float b = 0.03;
    const float c = 2.43;
    const float d = 0.59;
    const float e = 0.14;

    vec3 mapped = clamp((color * (a * color + b)) / (color * (c * color + d) + e), 0.0, 1.0);

    gl_FragColor = vec4(mapped, 1.0);
}
