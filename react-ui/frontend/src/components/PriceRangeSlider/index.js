import React, { Component } from 'react';
import { Range } from 'rc-slider';
import 'rc-slider/assets/index.css';
import './index.css';

class PriceRangeSlider extends Component {
  render() {
    const { min, max, value, onChange, onAfterChange } = this.props;
    return (
      <div className="price-range-slider">
        <div className="price-range-labels">
          <span className="price-label">${value[0]}</span>
          <span className="price-label">${value[1]}</span>
        </div>
        <Range
          min={min}
          max={max}
          value={value}
          onChange={onChange}
          onAfterChange={onAfterChange}
        />
      </div>
    );
  }
}

export default PriceRangeSlider;
