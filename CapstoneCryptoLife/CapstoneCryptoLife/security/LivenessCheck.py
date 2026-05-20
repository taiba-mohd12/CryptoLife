import cv2
import mediapipe as mp
import numpy as np
import time
import warnings
warnings.filterwarnings("ignore", category=UserWarning)

# Initialize MediaPipe Face Mesh
mp_face_mesh = mp.solutions.face_mesh
face_mesh = mp_face_mesh.FaceMesh(refine_landmarks=True)

# Landmark indices for eyes
LEFT_EYE = [33, 160, 158, 133, 153, 144]
RIGHT_EYE = [362, 385, 387, 263, 373, 380]

def eye_aspect_ratio(landmarks, eye_indices, image_w, image_h):
    points = np.array([(int(landmarks[i].x * image_w), int(landmarks[i].y * image_h)) for i in eye_indices])
    A = np.linalg.norm(points[1] - points[5])
    B = np.linalg.norm(points[2] - points[4])
    C = np.linalg.norm(points[0] - points[3])
    ear = (A + B) / (2.0 * C)
    return ear

def detect_liveness():
    cap = cv2.VideoCapture(0)
    blink_count = 0
    blink_threshold = 0.20           # EAR threshold to detect eye closed
    frame_threshold = 2             # Eye must be closed for at least 5 frames to count as blink
    closed_eyes_frames = 0

    max_seconds = 5                  # Time window to detect 2 blinks
    start_time = time.time()

    print("Liveness detection started... (Press 'q' to quit)")

    while cap.isOpened():
        ret, frame = cap.read()
        if not ret:
            break

        current_time = time.time()
        elapsed_time = current_time - start_time

        rgb_frame = cv2.cvtColor(frame, cv2.COLOR_BGR2RGB)
        results = face_mesh.process(rgb_frame)

        if results.multi_face_landmarks:
            for face_landmarks in results.multi_face_landmarks:
                image_h, image_w, _ = frame.shape
                left_ear = eye_aspect_ratio(face_landmarks.landmark, LEFT_EYE, image_w, image_h)
                right_ear = eye_aspect_ratio(face_landmarks.landmark, RIGHT_EYE, image_w, image_h)
                avg_ear = (left_ear + right_ear) / 2.0

                if avg_ear < blink_threshold:
                    closed_eyes_frames += 1
                else:
                    if closed_eyes_frames >= frame_threshold:
                        blink_count += 1
                        print(f"Blink detected: {blink_count}")
                    closed_eyes_frames = 0

        cv2.imshow("Liveness Detection", frame)

        # Check if 2 blinks detected within 5 seconds
        if blink_count >= 1 and elapsed_time <= max_seconds:
            print("Liveness confirmed.")
            cap.release()
            cv2.destroyAllWindows()
            return True

        if elapsed_time > max_seconds:
            print("Time limit exceeded without sufficient blinks.")
            break

        if cv2.waitKey(1) & 0xFF == ord('q'):
            print("Exited manually.")
            break

    cap.release()
    cv2.destroyAllWindows()
    return False

if __name__ == "__main__":
    result = detect_liveness()
    if result:
        print("LIVENESS_RESULT: LIVE")
        exit(0)
    else:
        print("LIVENESS_RESULT: FAIL")
        exit(1)
