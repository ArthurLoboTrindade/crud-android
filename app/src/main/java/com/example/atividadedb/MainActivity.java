    package com.example.atividadedb;

    import static com.example.atividadedb.DBHelper.COL_ID;
    import static com.example.atividadedb.DBHelper.TABLE_USUARIOS;

    import android.content.ContentValues;
    import android.database.Cursor;
    import android.database.sqlite.SQLiteDatabase;
    import android.os.Bundle;
    import android.widget.*;
    import androidx.appcompat.app.AppCompatActivity;

    import com.example.atividadedb.DBHelper;

    import java.util.ArrayList;

    public class MainActivity extends AppCompatActivity {

        EditText editNome, editId;
        Button btnSalvar, btnListar, btnDeletar, btnUpdate;
        ListView listView;

        DBHelper dbHelper;
        ArrayAdapter<String> adapter;
        ArrayList<String> listaUsuarios;

        @Override
        protected void onCreate(Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            setContentView(R.layout.activity_main);

            editNome = findViewById(R.id.editNome);
            editId = findViewById(R.id.editId);
            btnSalvar = findViewById(R.id.btnSalvar);
            btnUpdate = findViewById(R.id.btnUpdate);
            btnDeletar = findViewById(R.id.btnDeletar);
            btnListar = findViewById(R.id.btnListar);
            listView = findViewById(R.id.listView);

            dbHelper = new DBHelper(this);
            listaUsuarios = new ArrayList<>();

            adapter = new ArrayAdapter<>(this,
                    android.R.layout.simple_list_item_1, listaUsuarios);
            listView.setAdapter(adapter);

            btnSalvar.setOnClickListener(v -> inserirUsuario());
            btnDeletar.setOnClickListener(v -> deletarUsuario());
            btnUpdate.setOnClickListener(v -> updateUsuario());
            btnListar.setOnClickListener(v -> listarUsuarios());

        }

        private void inserirUsuario() {


            ContentValues values = new ContentValues();
            values.put("nome", editNome.getText().toString());

            if (!jaTem(values)) {
                SQLiteDatabase db = dbHelper.getWritableDatabase();
                db.insert("usuarios", null, values);
                Toast.makeText(this, "Salvo!", Toast.LENGTH_SHORT).show();
                editNome.setText("");
            } else {
                Toast.makeText(this, "Já existe esse usuário!", Toast.LENGTH_SHORT).show();
                editNome.setText("");
            }
        }

        private void listarUsuarios() {
            listaUsuarios.clear();

            SQLiteDatabase db = dbHelper.getReadableDatabase();
            Cursor cursor = db.rawQuery("SELECT * FROM usuarios", null);

            while (cursor.moveToNext()) {
                String id = cursor.getString(0);
                String nome = cursor.getString(1);
                String aluno = id + "-" + nome;
                listaUsuarios.add(aluno);
            }

            cursor.close();
            adapter.notifyDataSetChanged();
        }

        private void deletarUsuario() {
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            String id = editId.getText().toString();

            db.delete(TABLE_USUARIOS, COL_ID + " = ?", new String[]{id});
            db.close();
            Toast.makeText(this, "Deletado!", Toast.LENGTH_SHORT).show();
            editNome.setText("");
            listarUsuarios();
        }

        private boolean jaTem(ContentValues n){
            String nome = n.getAsString("nome");

            SQLiteDatabase db = dbHelper.getReadableDatabase();
            Cursor cursor = db.rawQuery("SELECT * FROM usuarios WHERE nome = ?", new String[]{nome});
            boolean tem = cursor.getCount() > 0;

            cursor.close();
            db.close();
            return tem;
        }

        private void updateUsuario(){
            String id = editId.getText().toString();
            ContentValues values = new ContentValues();
            values.put("nome", editNome.getText().toString());

            SQLiteDatabase db = dbHelper.getWritableDatabase();
            db.update("usuarios", values, "id = ?", new String[]{id});
            db.close();
            listarUsuarios();
        }

    }