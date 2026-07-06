package com.friendaliases;

import lombok.AllArgsConstructor;

@AllArgsConstructor
public enum AliasNameLocation
{
	ABOVE_HEAD("Above head"),
	MODEL_CENTER("Center of model"),
	MODEL_RIGHT("Right of model");

	private final String name;

	@Override
	public String toString()
	{
		return name;
	}
}
