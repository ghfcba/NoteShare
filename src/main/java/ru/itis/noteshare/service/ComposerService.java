package ru.itis.noteshare.service;

import ru.itis.noteshare.dao.ComposerDao;
import ru.itis.noteshare.models.ComposerModel;
import ru.itis.noteshare.utils.DataConnection;

import java.util.ArrayList;
import java.util.List;

public class ComposerService {
    public ComposerDao composerDao = new ComposerDao(DataConnection.getConnection());

    public boolean checkComposer(ComposerModel composer){
        ComposerModel compFromDb = composerDao.getCompByFullName(composer.getFullName());

        if (compFromDb == null) {
            return false;
        }

        return composer.getFullName().toLowerCase().equals(compFromDb.getFullName().toLowerCase());
    }

    public ComposerModel getComposerByName(String fullname) {
        return composerDao.getCompByFullName(fullname);
    }

    public String compNameUpgrade(String fullName) {
        if (fullName == null) {
            return null;
        }
        return fullName.trim().replaceAll("\\s+", " ");
    }

    public boolean saveComposer(ComposerModel composer){
        if((checkComposer(composer))){
            return false;
        }
        String fullName = compNameUpgrade(composer.getFullName());
        composer.setFullName(fullName);

        System.out.println(composer);

        composerDao.saveComposer(composer);

        return true;
    }

    public ComposerModel getComposerById(Long composerId){
        return composerDao.getCompById(composerId);
    }


    public List<ComposerModel> getAllComposers(){
        return composerDao.getAllComposers();
    }

}
