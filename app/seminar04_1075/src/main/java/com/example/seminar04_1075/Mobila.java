package com.example.seminar04_1075;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "mobila")
public class Mobila implements Parcelable {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private String nume;
    private boolean esteAsamblata;
    private String material;
    private String categorie;
    private float calitate;
    private boolean inStoc;

    // Constructorul folosit de noi ȘI de Room (parametrii au aceleași nume ca și câmpurile)
    public Mobila(String nume, boolean esteAsamblata, String material, String categorie, float calitate, boolean inStoc) {
        this.nume = nume;
        this.esteAsamblata = esteAsamblata;
        this.material = material;
        this.categorie = categorie;
        this.calitate = calitate;
        this.inStoc = inStoc;
    }

    // Constructorul pentru Parcelable – Room nu trebuie să-l folosească
    @Ignore
    protected Mobila(Parcel in) {
        id = in.readInt();
        nume = in.readString();
        esteAsamblata = in.readByte() != 0;
        material = in.readString();
        categorie = in.readString();
        calitate = in.readFloat();
        inStoc = in.readByte() != 0;
    }

    public static final Creator<Mobila> CREATOR = new Creator<Mobila>() {
        @Override
        public Mobila createFromParcel(Parcel in) {
            return new Mobila(in);
        }

        @Override
        public Mobila[] newArray(int size) {
            return new Mobila[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(id);                 // ATENȚIE: aceeași ordine ca în constructorul cu Parcel!
        dest.writeString(nume);
        dest.writeByte((byte) (esteAsamblata ? 1 : 0));
        dest.writeString(material);
        dest.writeString(categorie);
        dest.writeFloat(calitate);
        dest.writeByte((byte) (inStoc ? 1 : 0));
    }

    @Override
    public String toString() {
        return "Mobila creată:\nNume: " + nume + "\nCategorie: " + categorie +
                "\nMaterial: " + material + "\nAsamblată: " + (esteAsamblata ? "Da" : "Nu") +
                "\nÎn stoc: " + (inStoc ? "Da" : "Nu") + "\nCalitate: " + calitate + "/5 stele";
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNume() { return nume; }
    public boolean isEsteAsamblata() { return esteAsamblata; }
    public String getMaterial() { return material; }
    public String getCategorie() { return categorie; }
    public float getCalitate() { return calitate; }
    public boolean isInStoc() { return inStoc; }
}