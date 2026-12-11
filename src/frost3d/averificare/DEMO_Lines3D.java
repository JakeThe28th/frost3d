package frost3d.averificare;

import java.io.FileNotFoundException;
import java.io.IOException;

import org.joml.Matrix4f;
import org.joml.Vector2i;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.glfw.GLFW;

import frost3d.Framebuffer;
import frost3d.GLState;
import frost3d.Shapes;
import frost3d.data.BuiltinShaders;
import frost3d.enums.CursorType;
import frost3d.implementations.SimpleCanvas;
import frost3d.implementations.SimpleMesh;
import frost3d.implementations.SimpleTextRenderer;
import frost3d.implementations.SimpleTexture;
import frost3d.implementations.SimpleWindow;

public class DEMO_Lines3D {
	
	static Vector4f WHITE = new Vector4f(1,1,1,1);
	static Vector4f BLACK = new Vector4f(0,0,0,1);
	static Vector4f RED   = new Vector4f(1,0,0,1);
	static Vector4f YELLOW = new Vector4f(1,1,0,1);
	static Vector4f TRYELLOW = new Vector4f(1,1,0,.6f);
	static Vector4f TRBLUE = new Vector4f(0,0,1,.6f);
	static Vector4f TRORANGE = new Vector4f(1,.5f,0,.6f);

	public static void main(String[] arg) throws FileNotFoundException, IOException {
		
		GLState.initializeGLFW();
		SimpleWindow window = new SimpleWindow(512, 512, "Lines3DTest");
		BuiltinShaders.init();
		SimpleCanvas canvas = new SimpleCanvas();
		canvas.textrenderer(new SimpleTextRenderer());
		canvas.adopt(new Framebuffer(window.width, window.height));
		SimpleCanvas canvas_screen = new SimpleCanvas();
		canvas_screen.textrenderer(new SimpleTextRenderer());

		
		Matrix4f mat = new Matrix4f();
		mat.translate(300, 600, 0);
		mat.scale(300, -300, 300);
		
		canvas.size(window.width, window.height);
		canvas_screen.size(window.width, window.height);

		Matrix4f world_mat = new Matrix4f().perspective(1, window.width/(float)window.height, 0.01f, 4000);
		Matrix4f world_mat_temp = new Matrix4f(world_mat);
		Matrix4f rotation_only_mat = new Matrix4f();

		Vector3f pos = new Vector3f(-130, -90, -880);
		Vector3f rot = new Vector3f(0.22f, -0.12f, 3.13f);
		Vector4f move = new Vector4f();
		
		canvas.push_depth_test(true);
		
		Vector2i last_mp = new Vector2i();
		
		float bobtime = 0;
		
		while (!window.should_close()) {
			if (window.width != canvas.width() || window.height != canvas.height()) {
				canvas.size(window.width, window.height);
				canvas.adopt(new Framebuffer(window.width, window.height));
				canvas_screen.size(window.width, window.height);
				world_mat = new Matrix4f().perspective(1, window.width/(float)window.height, 0.01f, 4000);
			}
			
			canvas.world_transform(world_mat_temp);
			//canvas.rect(30, 40, 100, 400, 0);
			
			
			canvas.color(BLACK);
			canvas.text(10, 10, 0, "XYZ " + pos.x + ", " + pos.y + ", " + pos.z);
			canvas.text(10, 30, 0, "ROT " + rot.x + ", " + rot.y + ", " + rot.z);

			Vector2i mp = window.input().mousePos();
			
			if (window.input().mouseButtonDown(GLFW.GLFW_MOUSE_BUTTON_LEFT)) {
				window.input().cursor(CursorType.POINTING_HAND_CURSOR);
				rot.add((mp.y-last_mp.y) / 400f, (mp.x-last_mp.x) / 400f, 0);
			}
			
			if (window.input().mouseButtonDown(GLFW.GLFW_MOUSE_BUTTON_RIGHT)) {
				window.input().cursor(CursorType.POINTING_HAND_CURSOR);
				rot.add(0, 0, (last_mp.y-mp.y) / 100f);
			}
			
			float spd = 10f;
			
			move.set(0,0,0,1);
			if (window.input().keyDown(GLFW.GLFW_KEY_W)) move.add(0, 0, spd, 0);
			if (window.input().keyDown(GLFW.GLFW_KEY_A)) move.add(spd, 0, 0, 0);
			if (window.input().keyDown(GLFW.GLFW_KEY_S)) move.add(0, 0, -spd, 0);
			if (window.input().keyDown(GLFW.GLFW_KEY_D)) move.add(-spd, 0, 0, 0);
			if (window.input().keyDown(GLFW.GLFW_KEY_Q)) pos.add(0, -spd, 0);
			if (window.input().keyDown(GLFW.GLFW_KEY_E)) pos.add(0, spd, 0);
			rotation_only_mat.identity();
			rotation_only_mat.rotateXYZ(rot.x, rot.y, rot.z);
			rotation_only_mat.invert();
			rotation_only_mat.transform(move);
			pos.add(move.x, move.y, move.z);
			
			world_mat_temp.set(world_mat);
			world_mat_temp.rotateXYZ(rot);
			world_mat_temp.translate(pos);

			last_mp.set(window.input().mousePos());

			
			
			canvas.draw_frame();
			
			bobtime += 0.01f;
			int bob = (int) (Math.sin(bobtime) * 100);
			int bobby = (int) (Math.cos(bobtime) * 100);

			canvas.color(RED);
			canvas.dot(10 + bob, 10, 10, 10);
			canvas.color(YELLOW);
			canvas.dot(100 + bob, 410, 210, 10);
			
			canvas.color(TRYELLOW);
			canvas.dot(100 + bob, 410, 10, 10);
			Shapes.line(canvas, 10 + bob, 10, 100 + bob, 410, 10, 6);

			Shapes.line(canvas, 10 + bob, 10, 10, 100 + bob, 410, 210, 6);

			canvas.color(TRBLUE);
			canvas.dot(10 + bob, 410, 210, 10);
			Shapes.line(canvas, 10 + bob, 10, 10, 10 + bob, 410, 210, 6);
			
			canvas.color(TRORANGE);
			canvas.dot(10 + bob, 410 + bobby, -210, 10);
			Shapes.line(canvas, 10 + bob, 10, 10, 10 + bob, 410 + bobby, -210, 6);
			
			canvas.color(TRORANGE);
			canvas.dot(10 + bob  + bobby, 410 + bob, -210 + bobby, 10);
			Shapes.line(canvas, 10 + bob , 10, 10, 10 + bob  + bobby, 410 + bob, -210 + bobby, 6);
			
			// ... //
			
			canvas_screen.color(WHITE);
			canvas_screen.rect(0, window.height, window.width, 0, 0, canvas.framebuffer().texture());
			
			canvas_screen.color(BLACK);
			canvas_screen.text(10, 10, 0, "XYZ " + pos.x + ", " + pos.y + ", " + pos.z);
			canvas_screen.text(10, 30, 0, "ROT " + rot.x + ", " + rot.y + ", " + rot.z);

			
			canvas_screen.draw_frame();
			window.tick();
		}
		
	}

	// 	public SimpleMesh(float[] vertices, float[] texcoords, int[] indices) { ... }
	
	private static SimpleMesh getTestMesh() {
		// TODO Auto-generated method stub
		return new SimpleMesh(TestMeshData.vertices(), TestMeshData.texcoords(), TestMeshData.indices());
	}

}
