import util.DBConnection;

public class TestConnection {

    public static void main(String[] args) {
        try {
			DBConnection.getConnection();
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
    }

}