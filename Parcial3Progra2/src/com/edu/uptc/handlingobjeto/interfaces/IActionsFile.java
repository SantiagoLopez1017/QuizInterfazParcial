package com.edu.uptc.handlingobjeto.interfaces;

import com.edu.uptc.handlingobjeto.enums.ETypeFileEnum;

public interface IActionsFile {
	public void loadFile(ETypeFileEnum eTypeFileEnum);
	public void dumpFile(ETypeFileEnum eTypeFileEnum);
}
