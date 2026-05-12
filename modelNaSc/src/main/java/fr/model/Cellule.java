package fr.model;

public class Cellule {
    // La vmax sera un attribut de la route et non de la cellule
    private int vitesse;
    // Une cellule est soit vide, soit contient une voiture
    private boolean estVide;

    public Cellule(){
        this.estVide=true;
        this.vitesse=0;
    }

    public boolean estVide(){
        return this.estVide;
    }
    public void setEstVide(boolean estVide){
        this.estVide = estVide;
    }

    public int getVitesse(){
        return this.vitesse;
    }
    public void setVitesse(int nouvVitesse){
        if(nouvVitesse<0){
            this.vitesse=0;
        }
        else {
            this.vitesse = nouvVitesse;
        }
    }

    public void accelerer(int vMax){
        if(this.vitesse+1 <= vMax){
            setVitesse(this.vitesse+1);
        }
    }
    public void ralentir(int distance){
        if(vitesse>distance){
            setVitesse(distance);
        }
    }
}
